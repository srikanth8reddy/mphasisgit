package com.mphasis.incidentrca.service;

import com.mphasis.incidentrca.config.AiPromptConfig;
import com.mphasis.incidentrca.dto.AiAnalysisResponse;
import com.mphasis.incidentrca.dto.RootCauseAnalysisResponse;
import com.mphasis.incidentrca.model.Incident;
import com.mphasis.incidentrca.model.IncidentAlert;
import com.mphasis.incidentrca.model.IncidentLog;
import com.mphasis.incidentrca.model.IncidentMetric;
import com.mphasis.incidentrca.model.RootCauseAnalysis;
import com.mphasis.incidentrca.repository.IncidentAlertRepository;
import com.mphasis.incidentrca.repository.IncidentLogRepository;
import com.mphasis.incidentrca.repository.IncidentMetricRepository;
import com.mphasis.incidentrca.repository.RootCauseAnalysisRepository;
import com.mphasis.incidentrca.util.IncidentMapper;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AnalysisService {

    private final IncidentService incidentService;
    private final IncidentLogRepository logRepository;
    private final IncidentAlertRepository alertRepository;
    private final IncidentMetricRepository metricRepository;
    private final RootCauseAnalysisRepository analysisRepository;
    private final AiProviderHealthService aiProviderHealthService;
    private final Executor incidentAnalysisExecutor;
    private final IncidentSummaryCacheService summaryCacheService;
    private final Optional<ChatClient> chatClient;
    private final String modelName;

    public AnalysisService(IncidentService incidentService,
                           IncidentLogRepository logRepository,
                           IncidentAlertRepository alertRepository,
                           IncidentMetricRepository metricRepository,
                           RootCauseAnalysisRepository analysisRepository,
                           AiProviderHealthService aiProviderHealthService,
                           @Qualifier("incidentAnalysisExecutor") Executor incidentAnalysisExecutor,
                           IncidentSummaryCacheService summaryCacheService,
                           ObjectProvider<ChatClient.Builder> chatClientBuilder,
                           @Value("${spring.ai.ollama.chat.options.model:llama3.1}") String modelName) {
        this.incidentService = incidentService;
        this.logRepository = logRepository;
        this.alertRepository = alertRepository;
        this.metricRepository = metricRepository;
        this.analysisRepository = analysisRepository;
        this.aiProviderHealthService = aiProviderHealthService;
        this.incidentAnalysisExecutor = incidentAnalysisExecutor;
        this.summaryCacheService = summaryCacheService;
        this.chatClient = Optional.ofNullable(chatClientBuilder.getIfAvailable()).map(ChatClient.Builder::build);
        this.modelName = modelName;
    }

    public RootCauseAnalysisResponse analyze(String incidentId) {
        log.info("RCA analysis requested for incidentId={}", incidentId);
        Incident incident = incidentService.getIncidentEntity(incidentId);
        CompletableFuture<List<IncidentLog>> logsFuture = CompletableFuture.supplyAsync(
                () -> logRepository.findTop50ByIncidentIdOrderByTimestampDesc(incidentId),
                incidentAnalysisExecutor);
        CompletableFuture<List<IncidentAlert>> alertsFuture = CompletableFuture.supplyAsync(
                () -> alertRepository.findTop50ByIncidentIdOrderByTriggeredAtDesc(incidentId),
                incidentAnalysisExecutor);
        CompletableFuture<List<IncidentMetric>> metricsFuture = CompletableFuture.supplyAsync(
                () -> metricRepository.findTop50ByIncidentIdOrderByCapturedAtDesc(incidentId),
                incidentAnalysisExecutor);

        CompletableFuture.allOf(logsFuture, alertsFuture, metricsFuture).join();
        List<IncidentLog> logs = logsFuture.join();
        List<IncidentAlert> alerts = alertsFuture.join();
        List<IncidentMetric> metrics = metricsFuture.join();
        log.info("Fetched RCA context from MongoDB in parallel for incidentId={} logs={} alerts={} metrics={}",
                incidentId, logs.size(), alerts.size(), metrics.size());

        Optional<AiAnalysisResponse> aiResponseOptional = callAi(incident, logs, alerts, metrics);
        boolean aiGenerated = aiResponseOptional.isPresent();
        AiAnalysisResponse aiResponse = aiResponseOptional
                .orElseGet(() -> fallbackAnalysis(incident, logs, alerts, metrics));

        RootCauseAnalysis saved = analysisRepository.save(RootCauseAnalysis.builder()
                .incidentId(incidentId)
                .probableRootCause(aiResponse.getProbableRootCause())
                .impactedService(aiResponse.getImpactedService())
                .confidenceScore(normalizeConfidence(aiResponse.getConfidenceScore()))
                .evidence(nullSafe(aiResponse.getEvidence()))
                .recommendedActions(nullSafe(aiResponse.getRecommendedActions()))
                .incidentSummary(aiResponse.getIncidentSummary())
                .modelName(aiGenerated ? modelName : "local-fallback")
                .build());
        summaryCacheService.evictSummary(incidentId);
        log.info("RCA analysis saved for incidentId={} analysisId={} source={}",
                incidentId, saved.getId(), saved.getModelName());

        return IncidentMapper.toAnalysisResponse(saved);
    }

    private Optional<AiAnalysisResponse> callAi(Incident incident, List<IncidentLog> logs,
                                                List<IncidentAlert> alerts, List<IncidentMetric> metrics) {
        if (chatClient.isEmpty()) {
            log.warn("Spring AI ChatClient is not available. Using local fallback for incidentId={}", incident.getId());
            return Optional.empty();
        }
        if (!aiProviderHealthService.isOllamaAvailable()) {
            log.warn("Ollama is not reachable. Skipping Spring AI call and using local fallback for incidentId={}",
                    incident.getId());
            return Optional.empty();
        }
        try {
            log.info("Sending RCA prompt to Spring AI provider. incidentId={} model={} logs={} alerts={} metrics={}",
                    incident.getId(), modelName, logs.size(), alerts.size(), metrics.size());
            AiAnalysisResponse response = chatClient.get()
                    .prompt()
                    .system(AiPromptConfig.SYSTEM_PROMPT)
                    .user(user -> user.text(AiPromptConfig.ROOT_CAUSE_TEMPLATE)
                            .param("incident", incident)
                            .param("logs", logs)
                            .param("alerts", alerts)
                            .param("metrics", metrics))
                    .call()
                    .entity(AiAnalysisResponse.class);
            log.info("Received RCA response from Spring AI provider. incidentId={} model={} responsePresent={}",
                    incident.getId(), modelName, response != null);
            return Optional.ofNullable(response);
        } catch (RuntimeException ex) {
            log.warn("AI analysis failed for incidentId={}. Using local fallback. reason={}",
                    incident.getId(), ex.getMessage());
            return Optional.empty();
        }
    }

    private AiAnalysisResponse fallbackAnalysis(Incident incident, List<IncidentLog> logs,
                                                List<IncidentAlert> alerts, List<IncidentMetric> metrics) {
        log.info("Generating local fallback RCA analysis for incidentId={}", incident.getId());
        String impactedService = logs.stream()
                .filter(log -> log.getServiceName() != null)
                .collect(java.util.stream.Collectors.groupingBy(IncidentLog::getServiceName, java.util.stream.Collectors.counting()))
                .entrySet()
                .stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse(incident.getServiceName());

        List<String> severeMessages = logs.stream()
                .filter(log -> log.getSeverity() != null)
                .sorted(Comparator.comparing(IncidentLog::getTimestamp, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .map(log -> "%s %s: %s".formatted(log.getTimestamp(), log.getSeverity(), log.getMessage()))
                .toList();

        List<String> metricSpikes = metrics.stream()
                .filter(metric -> metric.getBaselineValue() != null && metric.getCurrentValue() != null)
                .filter(metric -> metric.getBaselineValue() == 0 || metric.getCurrentValue() >= metric.getBaselineValue() * 1.5)
                .map(metric -> "%s/%s moved from %.2f to %.2f %s".formatted(
                        metric.getServiceName(), metric.getMetricName(), metric.getBaselineValue(),
                        metric.getCurrentValue(), metric.getUnit()))
                .toList();

        AiAnalysisResponse response = new AiAnalysisResponse();
        response.setImpactedService(impactedService);
        response.setProbableRootCause("Correlated high-severity logs, active alerts, and metric deviations indicate instability in "
                + impactedService + ".");
        response.setConfidenceScore(calculateFallbackConfidence(logs, alerts, metricSpikes));
        response.setEvidence(java.util.stream.Stream.concat(severeMessages.stream(), metricSpikes.stream())
                .filter(Objects::nonNull)
                .limit(10)
                .toList());
        response.setRecommendedActions(List.of(
                "Review the first high-severity errors around the incident start time.",
                "Check recent deployments, configuration changes, and dependency health for " + impactedService + ".",
                "Stabilize the service, then validate metrics return to baseline."
        ));
        response.setIncidentSummary("Incident " + incident.getTitle() + " is affecting " + impactedService
                + " with " + logs.size() + " logs, " + alerts.size() + " alerts, and " + metrics.size()
                + " metric documents available for analysis.");
        return response;
    }

    private Double calculateFallbackConfidence(List<IncidentLog> logs, List<IncidentAlert> alerts, List<String> metricSpikes) {
        double score = 0.35;
        if (!logs.isEmpty()) {
            score += 0.2;
        }
        if (!alerts.isEmpty()) {
            score += 0.2;
        }
        if (!metricSpikes.isEmpty()) {
            score += 0.15;
        }
        return Math.min(score, 0.9);
    }

    private Double normalizeConfidence(Double confidenceScore) {
        if (confidenceScore == null) {
            return 0.5;
        }
        return Math.max(0.0, Math.min(1.0, confidenceScore));
    }

    private List<String> nullSafe(List<String> values) {
        return values == null ? List.of() : values;
    }
}

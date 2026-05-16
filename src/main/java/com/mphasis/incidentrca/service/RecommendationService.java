package com.mphasis.incidentrca.service;

import com.mphasis.incidentrca.config.AiPromptConfig;
import com.mphasis.incidentrca.dto.AiRecommendationResponse;
import com.mphasis.incidentrca.dto.RecommendationResponse;
import com.mphasis.incidentrca.exception.ResourceNotFoundException;
import com.mphasis.incidentrca.model.Incident;
import com.mphasis.incidentrca.model.Recommendation;
import com.mphasis.incidentrca.model.RootCauseAnalysis;
import com.mphasis.incidentrca.repository.RecommendationRepository;
import com.mphasis.incidentrca.repository.RootCauseAnalysisRepository;
import com.mphasis.incidentrca.util.IncidentMapper;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RecommendationService {

    private final IncidentService incidentService;
    private final RootCauseAnalysisRepository analysisRepository;
    private final RecommendationRepository recommendationRepository;
    private final AiProviderHealthService aiProviderHealthService;
    private final IncidentSummaryCacheService summaryCacheService;
    private final Optional<ChatClient> chatClient;
    private final String modelName;

    public RecommendationService(IncidentService incidentService,
                                 RootCauseAnalysisRepository analysisRepository,
                                 RecommendationRepository recommendationRepository,
                                 AiProviderHealthService aiProviderHealthService,
                                 IncidentSummaryCacheService summaryCacheService,
                                 ObjectProvider<ChatClient.Builder> chatClientBuilder,
                                 @Value("${spring.ai.ollama.chat.options.model:llama3.1}") String modelName) {
        this.incidentService = incidentService;
        this.analysisRepository = analysisRepository;
        this.recommendationRepository = recommendationRepository;
        this.aiProviderHealthService = aiProviderHealthService;
        this.summaryCacheService = summaryCacheService;
        this.chatClient = Optional.ofNullable(chatClientBuilder.getIfAvailable()).map(ChatClient.Builder::build);
        this.modelName = modelName;
    }

    public RecommendationResponse generate(String incidentId) {
        log.info("Recommendation generation requested for incidentId={}", incidentId);
        Incident incident = incidentService.getIncidentEntity(incidentId);
        RootCauseAnalysis analysis = analysisRepository.findFirstByIncidentIdOrderByCreatedAtDesc(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Run root cause analysis before recommendations for incident: " + incidentId));
        log.info("Fetched latest RCA analysis from MongoDB for recommendations. incidentId={} analysisId={}",
                incidentId, analysis.getId());

        Optional<AiRecommendationResponse> aiResponseOptional = callAi(incident, analysis);
        boolean aiGenerated = aiResponseOptional.isPresent();
        AiRecommendationResponse aiResponse = aiResponseOptional
                .orElseGet(() -> fallbackRecommendation(incident, analysis));

        Recommendation saved = recommendationRepository.save(Recommendation.builder()
                .incidentId(incidentId)
                .summary(aiResponse.getSummary())
                .actions(nullSafe(aiResponse.getActions()))
                .preventiveMeasures(nullSafe(aiResponse.getPreventiveMeasures()))
                .modelName(aiGenerated ? modelName : "local-fallback")
                .build());
        summaryCacheService.evictSummary(incidentId);
        log.info("Recommendation saved for incidentId={} recommendationId={} source={}",
                incidentId, saved.getId(), saved.getModelName());

        return IncidentMapper.toRecommendationResponse(saved);
    }

    private Optional<AiRecommendationResponse> callAi(Incident incident, RootCauseAnalysis analysis) {
        if (chatClient.isEmpty()) {
            log.warn("Spring AI ChatClient is not available. Using local recommendation fallback for incidentId={}",
                    incident.getId());
            return Optional.empty();
        }
        if (!aiProviderHealthService.isOllamaAvailable()) {
            log.warn("Ollama is not reachable. Skipping Spring AI call and using local recommendation fallback for incidentId={}",
                    incident.getId());
            return Optional.empty();
        }
        try {
            log.info("Sending recommendation prompt to Spring AI provider. incidentId={} analysisId={} model={}",
                    incident.getId(), analysis.getId(), modelName);
            AiRecommendationResponse response = chatClient.get()
                    .prompt()
                    .system(AiPromptConfig.SYSTEM_PROMPT)
                    .user(user -> user.text(AiPromptConfig.RECOMMENDATION_TEMPLATE)
                            .param("incident", incident)
                            .param("analysis", analysis))
                    .call()
                    .entity(AiRecommendationResponse.class);
            log.info("Received recommendation response from Spring AI provider. incidentId={} model={} responsePresent={}",
                    incident.getId(), modelName, response != null);
            return Optional.ofNullable(response);
        } catch (RuntimeException ex) {
            log.warn("AI recommendation failed for incidentId={}. Using local fallback. reason={}",
                    incident.getId(), ex.getMessage());
            return Optional.empty();
        }
    }

    private AiRecommendationResponse fallbackRecommendation(Incident incident, RootCauseAnalysis analysis) {
        log.info("Generating local fallback recommendations for incidentId={}", incident.getId());
        AiRecommendationResponse response = new AiRecommendationResponse();
        response.setSummary("Recommended recovery plan for " + incident.getServiceName() + ": " + analysis.getProbableRootCause());
        response.setActions(analysis.getRecommendedActions());
        response.setPreventiveMeasures(List.of(
                "Add alert thresholds for leading indicators observed in this incident.",
                "Create or update a runbook for " + analysis.getImpactedService() + ".",
                "Review deployment controls and rollback readiness for the impacted service."
        ));
        return response;
    }

    private List<String> nullSafe(List<String> values) {
        return values == null ? List.of() : values;
    }
}

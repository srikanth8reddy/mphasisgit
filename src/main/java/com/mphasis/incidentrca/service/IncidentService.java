package com.mphasis.incidentrca.service;

import com.mphasis.incidentrca.dto.CreateIncidentRequest;
import com.mphasis.incidentrca.dto.IncidentResponse;
import com.mphasis.incidentrca.dto.IncidentSummaryResponse;
import com.mphasis.incidentrca.exception.ResourceNotFoundException;
import com.mphasis.incidentrca.model.Incident;
import com.mphasis.incidentrca.model.IncidentStatus;
import com.mphasis.incidentrca.repository.IncidentAlertRepository;
import com.mphasis.incidentrca.repository.IncidentLogRepository;
import com.mphasis.incidentrca.repository.IncidentMetricRepository;
import com.mphasis.incidentrca.repository.IncidentRepository;
import com.mphasis.incidentrca.repository.RecommendationRepository;
import com.mphasis.incidentrca.repository.RootCauseAnalysisRepository;
import com.mphasis.incidentrca.util.IncidentMapper;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentLogRepository logRepository;
    private final IncidentAlertRepository alertRepository;
    private final IncidentMetricRepository metricRepository;
    private final RootCauseAnalysisRepository analysisRepository;
    private final RecommendationRepository recommendationRepository;
    private final IncidentSummaryCacheService summaryCacheService;
    private final IncidentEventPublisher eventPublisher;

    public IncidentResponse createIncident(CreateIncidentRequest request) {
        Incident incident = Incident.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .serviceName(request.getServiceName())
                .severity(request.getSeverity())
                .status(IncidentStatus.OPEN)
                .occurredAt(request.getOccurredAt() == null ? Instant.now() : request.getOccurredAt())
                .build();
        Incident saved = incidentRepository.save(incident);
        eventPublisher.publishIncidentCreated(saved.getId(), saved);
        return IncidentMapper.toIncidentResponse(saved);
    }

    public Incident getIncidentEntity(String incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + incidentId));
    }

    public IncidentResponse getIncident(String incidentId) {
        return IncidentMapper.toIncidentResponse(getIncidentEntity(incidentId));
    }

    public IncidentSummaryResponse getSummary(String incidentId) {
        return summaryCacheService.getSummary(incidentId)
                .orElseGet(() -> buildAndCacheSummary(incidentId));
    }

    private IncidentSummaryResponse buildAndCacheSummary(String incidentId) {
        Incident incident = getIncidentEntity(incidentId);
        IncidentSummaryResponse summary = IncidentSummaryResponse.builder()
                .incident(IncidentMapper.toIncidentResponse(incident))
                .logCount(logRepository.countByIncidentId(incidentId))
                .alertCount(alertRepository.countByIncidentId(incidentId))
                .metricCount(metricRepository.countByIncidentId(incidentId))
                .latestAnalysis(analysisRepository.findFirstByIncidentIdOrderByCreatedAtDesc(incidentId)
                        .map(IncidentMapper::toAnalysisResponse)
                        .orElse(null))
                .recommendations(recommendationRepository.findByIncidentIdOrderByCreatedAtDesc(incidentId)
                        .stream()
                        .map(IncidentMapper::toRecommendationResponse)
                        .toList())
                .build();
        summaryCacheService.cacheSummary(incidentId, summary);
        return summary;
    }
}

package com.mphasis.incidentrca.util;

import com.mphasis.incidentrca.dto.IncidentResponse;
import com.mphasis.incidentrca.dto.RecommendationResponse;
import com.mphasis.incidentrca.dto.RootCauseAnalysisResponse;
import com.mphasis.incidentrca.model.Incident;
import com.mphasis.incidentrca.model.Recommendation;
import com.mphasis.incidentrca.model.RootCauseAnalysis;
import java.util.ArrayList;

public final class IncidentMapper {

    private IncidentMapper() {
    }

    public static IncidentResponse toIncidentResponse(Incident incident) {
        return IncidentResponse.builder()
                .id(incident.getId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .serviceName(incident.getServiceName())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .occurredAt(incident.getOccurredAt())
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .build();
    }

    public static RootCauseAnalysisResponse toAnalysisResponse(RootCauseAnalysis analysis) {
        return RootCauseAnalysisResponse.builder()
                .id(analysis.getId())
                .incidentId(analysis.getIncidentId())
                .probableRootCause(analysis.getProbableRootCause())
                .impactedService(analysis.getImpactedService())
                .confidenceScore(analysis.getConfidenceScore())
                .evidence(new ArrayList<>(analysis.getEvidence()))
                .recommendedActions(new ArrayList<>(analysis.getRecommendedActions()))
                .incidentSummary(analysis.getIncidentSummary())
                .createdAt(analysis.getCreatedAt())
                .build();
    }

    public static RecommendationResponse toRecommendationResponse(Recommendation recommendation) {
        return RecommendationResponse.builder()
                .id(recommendation.getId())
                .incidentId(recommendation.getIncidentId())
                .summary(recommendation.getSummary())
                .actions(new ArrayList<>(recommendation.getActions()))
                .preventiveMeasures(new ArrayList<>(recommendation.getPreventiveMeasures()))
                .createdAt(recommendation.getCreatedAt())
                .build();
    }
}

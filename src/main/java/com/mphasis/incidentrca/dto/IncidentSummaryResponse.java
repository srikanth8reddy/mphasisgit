package com.mphasis.incidentrca.dto;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IncidentSummaryResponse {
    private IncidentResponse incident;
    private long logCount;
    private long alertCount;
    private long metricCount;
    private RootCauseAnalysisResponse latestAnalysis;
    private List<RecommendationResponse> recommendations;
}

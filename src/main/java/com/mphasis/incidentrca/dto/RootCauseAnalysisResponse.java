package com.mphasis.incidentrca.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RootCauseAnalysisResponse {
    private String id;
    private String incidentId;
    private String probableRootCause;
    private String impactedService;
    private Double confidenceScore;
    private List<String> evidence = new ArrayList<>();
    private List<String> recommendedActions = new ArrayList<>();
    private String incidentSummary;
    private Instant createdAt;
}

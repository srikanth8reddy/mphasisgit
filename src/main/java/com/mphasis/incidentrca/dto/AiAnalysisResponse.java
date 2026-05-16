package com.mphasis.incidentrca.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class AiAnalysisResponse {
    private String probableRootCause;
    private String impactedService;
    private Double confidenceScore;
    private List<String> evidence = new ArrayList<>();
    private List<String> recommendedActions = new ArrayList<>();
    private String incidentSummary;
}

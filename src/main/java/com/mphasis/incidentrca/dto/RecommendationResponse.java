package com.mphasis.incidentrca.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RecommendationResponse {
    private String id;
    private String incidentId;
    private String summary;
    private List<String> actions = new ArrayList<>();
    private List<String> preventiveMeasures = new ArrayList<>();
    private Instant createdAt;
}

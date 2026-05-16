package com.mphasis.incidentrca.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class AiRecommendationResponse {
    private String summary;
    private List<String> actions = new ArrayList<>();
    private List<String> preventiveMeasures = new ArrayList<>();
}

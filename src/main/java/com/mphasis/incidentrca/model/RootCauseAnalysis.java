package com.mphasis.incidentrca.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "root_cause_analysis")
public class RootCauseAnalysis {
    @Id
    private String id;

    @Indexed
    private String incidentId;

    private String probableRootCause;
    private String impactedService;
    private Double confidenceScore;
    private List<String> evidence = new ArrayList<>();
    private List<String> recommendedActions = new ArrayList<>();
    private String incidentSummary;
    private String modelName;

    @CreatedDate
    private Instant createdAt;
}

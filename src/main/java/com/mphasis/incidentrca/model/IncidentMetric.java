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
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "incident_metrics")
@CompoundIndex(name = "metric_incident_service_name_idx", def = "{'incidentId': 1, 'serviceName': 1, 'metricName': 1}")
public class IncidentMetric {
    @Id
    private String id;

    @Indexed
    private String incidentId;

    private String serviceName;
    private String metricName;
    private String unit;
    private Double baselineValue;
    private Double currentValue;
    private List<MetricPoint> dataPoints = new ArrayList<>();
    private Instant capturedAt;

    @CreatedDate
    private Instant createdAt;
}

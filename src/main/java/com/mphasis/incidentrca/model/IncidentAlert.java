package com.mphasis.incidentrca.model;

import java.time.Instant;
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
@Document(collection = "incident_alerts")
@CompoundIndex(name = "alert_incident_service_ts_idx", def = "{'incidentId': 1, 'serviceName': 1, 'triggeredAt': -1}")
public class IncidentAlert {
    @Id
    private String id;

    @Indexed
    private String incidentId;

    private String alertName;
    private String serviceName;
    private Severity severity;
    private String description;
    private String source;
    private Instant triggeredAt;

    @CreatedDate
    private Instant createdAt;
}

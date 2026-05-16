package com.mphasis.incidentrca.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "incidents")
@CompoundIndex(name = "incident_service_severity_idx", def = "{'serviceName': 1, 'severity': 1}")
public class Incident {
    @Id
    private String id;

    @Indexed
    private String title;

    private String description;

    @Indexed
    private String serviceName;

    @Indexed
    private Severity severity;

    @Indexed
    private IncidentStatus status;

    private Instant occurredAt;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}

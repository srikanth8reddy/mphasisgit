package com.mphasis.incidentrca.dto;

import com.mphasis.incidentrca.model.IncidentStatus;
import com.mphasis.incidentrca.model.Severity;
import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IncidentResponse {
    private String id;
    private String title;
    private String description;
    private String serviceName;
    private Severity severity;
    private IncidentStatus status;
    private Instant occurredAt;
    private Instant createdAt;
    private Instant updatedAt;
}

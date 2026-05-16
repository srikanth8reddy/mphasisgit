package com.mphasis.incidentrca.dto;

import com.mphasis.incidentrca.model.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Data;

@Data
public class CreateIncidentRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String description;

    @NotBlank
    private String serviceName;

    @NotNull
    private Severity severity;

    private Instant occurredAt;
}

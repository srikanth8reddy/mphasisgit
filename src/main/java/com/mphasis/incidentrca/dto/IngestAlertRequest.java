package com.mphasis.incidentrca.dto;

import com.mphasis.incidentrca.model.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Data;

@Data
public class IngestAlertRequest {
    @NotBlank
    private String alertName;

    @NotBlank
    private String serviceName;

    @NotNull
    private Severity severity;

    @NotBlank
    private String description;

    private String source;
    private Instant triggeredAt;
}

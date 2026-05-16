package com.mphasis.incidentrca.dto;

import com.mphasis.incidentrca.model.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Data;

@Data
public class IngestLogRequest {
    @NotBlank
    private String serviceName;

    @NotNull
    private Severity severity;

    @NotBlank
    private String message;

    private String traceId;
    private String host;
    private Instant timestamp;
}

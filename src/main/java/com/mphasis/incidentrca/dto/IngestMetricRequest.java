package com.mphasis.incidentrca.dto;

import com.mphasis.incidentrca.model.MetricPoint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Data
public class IngestMetricRequest {
    @NotBlank
    private String serviceName;

    @NotBlank
    private String metricName;

    @NotBlank
    private String unit;

    private Double baselineValue;

    @NotNull
    private Double currentValue;

    @Valid
    private List<MetricPoint> dataPoints = new ArrayList<>();

    private Instant capturedAt;
}

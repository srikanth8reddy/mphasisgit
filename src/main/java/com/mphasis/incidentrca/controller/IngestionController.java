package com.mphasis.incidentrca.controller;

import com.mphasis.incidentrca.dto.IngestAlertRequest;
import com.mphasis.incidentrca.dto.IngestLogRequest;
import com.mphasis.incidentrca.dto.IngestMetricRequest;
import com.mphasis.incidentrca.dto.IngestionResponse;
import com.mphasis.incidentrca.service.IngestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents/{incidentId}")
@RequiredArgsConstructor
public class IngestionController {

    private final IngestionService ingestionService;

    @PostMapping("/logs")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public IngestionResponse ingestLog(@PathVariable String incidentId,
                                       @Valid @RequestBody IngestLogRequest request) {
        return ingestionService.ingestLog(incidentId, request);
    }

    @PostMapping("/alerts")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public IngestionResponse ingestAlert(@PathVariable String incidentId,
                                         @Valid @RequestBody IngestAlertRequest request) {
        return ingestionService.ingestAlert(incidentId, request);
    }

    @PostMapping("/metrics")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public IngestionResponse ingestMetric(@PathVariable String incidentId,
                                          @Valid @RequestBody IngestMetricRequest request) {
        return ingestionService.ingestMetric(incidentId, request);
    }
}

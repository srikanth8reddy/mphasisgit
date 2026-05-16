package com.mphasis.incidentrca.service;

import com.mphasis.incidentrca.dto.IngestAlertRequest;
import com.mphasis.incidentrca.dto.IngestLogRequest;
import com.mphasis.incidentrca.dto.IngestMetricRequest;
import com.mphasis.incidentrca.dto.IngestionResponse;
import com.mphasis.incidentrca.model.IncidentAlert;
import com.mphasis.incidentrca.model.IncidentLog;
import com.mphasis.incidentrca.model.IncidentMetric;
import com.mphasis.incidentrca.repository.IncidentAlertRepository;
import com.mphasis.incidentrca.repository.IncidentLogRepository;
import com.mphasis.incidentrca.repository.IncidentMetricRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IngestionService {

    private final IncidentService incidentService;
    private final IncidentLogRepository logRepository;
    private final IncidentAlertRepository alertRepository;
    private final IncidentMetricRepository metricRepository;
    private final IncidentSummaryCacheService summaryCacheService;
    private final IncidentEventPublisher eventPublisher;

    public IngestionResponse ingestLog(String incidentId, IngestLogRequest request) {
        incidentService.getIncidentEntity(incidentId);
        IncidentLog saved = logRepository.save(IncidentLog.builder()
                .incidentId(incidentId)
                .serviceName(request.getServiceName())
                .severity(request.getSeverity())
                .message(request.getMessage())
                .traceId(request.getTraceId())
                .host(request.getHost())
                .timestamp(request.getTimestamp() == null ? Instant.now() : request.getTimestamp())
                .build());
        summaryCacheService.evictSummary(incidentId);
        eventPublisher.publishLogIngested(incidentId, saved);
        return response(saved.getId(), incidentId, "incident_logs");
    }

    public IngestionResponse ingestAlert(String incidentId, IngestAlertRequest request) {
        incidentService.getIncidentEntity(incidentId);
        IncidentAlert saved = alertRepository.save(IncidentAlert.builder()
                .incidentId(incidentId)
                .alertName(request.getAlertName())
                .serviceName(request.getServiceName())
                .severity(request.getSeverity())
                .description(request.getDescription())
                .source(request.getSource())
                .triggeredAt(request.getTriggeredAt() == null ? Instant.now() : request.getTriggeredAt())
                .build());
        summaryCacheService.evictSummary(incidentId);
        eventPublisher.publishAlertIngested(incidentId, saved);
        return response(saved.getId(), incidentId, "incident_alerts");
    }

    public IngestionResponse ingestMetric(String incidentId, IngestMetricRequest request) {
        incidentService.getIncidentEntity(incidentId);
        IncidentMetric saved = metricRepository.save(IncidentMetric.builder()
                .incidentId(incidentId)
                .serviceName(request.getServiceName())
                .metricName(request.getMetricName())
                .unit(request.getUnit())
                .baselineValue(request.getBaselineValue())
                .currentValue(request.getCurrentValue())
                .dataPoints(request.getDataPoints())
                .capturedAt(request.getCapturedAt() == null ? Instant.now() : request.getCapturedAt())
                .build());
        summaryCacheService.evictSummary(incidentId);
        eventPublisher.publishMetricIngested(incidentId, saved);
        return response(saved.getId(), incidentId, "incident_metrics");
    }

    private IngestionResponse response(String id, String incidentId, String collection) {
        return IngestionResponse.builder()
                .id(id)
                .incidentId(incidentId)
                .collection(collection)
                .acceptedAt(Instant.now())
                .build();
    }
}

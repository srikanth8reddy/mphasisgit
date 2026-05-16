package com.mphasis.incidentrca.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class IncidentEventPublisher {

    private final Optional<KafkaTemplate<String, Object>> kafkaTemplate;
    private final boolean kafkaEnabled;
    private final String incidentEventsTopic;
    private final String logsTopic;
    private final String alertsTopic;
    private final String metricsTopic;

    public IncidentEventPublisher(ObjectProvider<KafkaTemplate<String, Object>> kafkaTemplateProvider,
                                  @Value("${app.kafka.enabled:false}") boolean kafkaEnabled,
                                  @Value("${app.kafka.topics.incident-events}") String incidentEventsTopic,
                                  @Value("${app.kafka.topics.incident-logs}") String logsTopic,
                                  @Value("${app.kafka.topics.incident-alerts}") String alertsTopic,
                                  @Value("${app.kafka.topics.incident-metrics}") String metricsTopic) {
        this.kafkaTemplate = Optional.ofNullable(kafkaTemplateProvider.getIfAvailable());
        this.kafkaEnabled = kafkaEnabled;
        this.incidentEventsTopic = incidentEventsTopic;
        this.logsTopic = logsTopic;
        this.alertsTopic = alertsTopic;
        this.metricsTopic = metricsTopic;
    }

    public void publishIncidentCreated(String incidentId, Object payload) {
        publish(incidentEventsTopic, incidentId, "INCIDENT_CREATED", payload);
    }

    public void publishLogIngested(String incidentId, Object payload) {
        publish(logsTopic, incidentId, "LOG_INGESTED", payload);
    }

    public void publishAlertIngested(String incidentId, Object payload) {
        publish(alertsTopic, incidentId, "ALERT_INGESTED", payload);
    }

    public void publishMetricIngested(String incidentId, Object payload) {
        publish(metricsTopic, incidentId, "METRIC_INGESTED", payload);
    }

    private void publish(String topic, String incidentId, String eventType, Object payload) {
        if (!kafkaEnabled || kafkaTemplate.isEmpty()) {
            log.debug("Kafka disabled. Skipping eventType={} incidentId={}", eventType, incidentId);
            return;
        }
        Map<String, Object> event = Map.of(
                "eventType", eventType,
                "incidentId", incidentId,
                "occurredAt", Instant.now().toString(),
                "payload", payload
        );
        try {
            kafkaTemplate.get().send(topic, incidentId, event);
            log.info("Kafka event published topic={} eventType={} incidentId={}", topic, eventType, incidentId);
        } catch (RuntimeException ex) {
            log.warn("Kafka event publish failed topic={} eventType={} incidentId={} reason={}",
                    topic, eventType, incidentId, ex.getMessage());
        }
    }
}

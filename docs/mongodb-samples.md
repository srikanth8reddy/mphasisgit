# Sample MongoDB Documents

Database: `incident_rca`

Kafka and Redis are optional runtime extensions. MongoDB remains the source of truth for all persisted documents below.

## incidents

```json
{
  "_id": "66470f6fd96a0a0e6bb9f101",
  "title": "Checkout latency spike",
  "description": "Customers report failed payments and slow checkout.",
  "serviceName": "checkout-service",
  "severity": "CRITICAL",
  "status": "OPEN",
  "occurredAt": "2026-05-16T06:10:00Z",
  "createdAt": "2026-05-16T06:10:05Z",
  "updatedAt": "2026-05-16T06:10:05Z"
}
```

## incident_logs

```json
{
  "_id": "66470fa8d96a0a0e6bb9f102",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "serviceName": "checkout-service",
  "severity": "CRITICAL",
  "message": "Payment provider timeout after 5000ms for traceId=abc-123",
  "traceId": "abc-123",
  "host": "checkout-pod-7",
  "timestamp": "2026-05-16T06:11:30Z",
  "createdAt": "2026-05-16T06:11:35Z"
}
```

## incident_alerts

```json
{
  "_id": "66470fbcd96a0a0e6bb9f103",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "alertName": "HighPaymentTimeoutRate",
  "serviceName": "checkout-service",
  "severity": "CRITICAL",
  "description": "Timeout rate exceeded 25% for 5 minutes.",
  "source": "prometheus",
  "triggeredAt": "2026-05-16T06:12:00Z",
  "createdAt": "2026-05-16T06:12:05Z"
}
```

## incident_metrics

```json
{
  "_id": "66470fd2d96a0a0e6bb9f104",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "serviceName": "checkout-service",
  "metricName": "payment_timeout_rate",
  "unit": "percent",
  "baselineValue": 2.0,
  "currentValue": 28.5,
  "dataPoints": [
    { "timestamp": "2026-05-16T06:08:00Z", "value": 2.1 },
    { "timestamp": "2026-05-16T06:10:00Z", "value": 14.7 },
    { "timestamp": "2026-05-16T06:12:00Z", "value": 28.5 }
  ],
  "capturedAt": "2026-05-16T06:12:30Z",
  "createdAt": "2026-05-16T06:12:35Z"
}
```

## root_cause_analysis

```json
{
  "_id": "66471005d96a0a0e6bb9f105",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "probableRootCause": "Payment provider dependency latency caused checkout request timeouts.",
  "impactedService": "checkout-service",
  "confidenceScore": 0.86,
  "evidence": [
    "CRITICAL timeout logs appeared immediately after the incident start.",
    "HighPaymentTimeoutRate fired at 2026-05-16T06:12:00Z.",
    "payment_timeout_rate increased from 2.0 to 28.5 percent."
  ],
  "recommendedActions": [
    "Fail over to the secondary payment provider.",
    "Increase circuit breaker visibility and verify timeout settings."
  ],
  "incidentSummary": "Checkout is failing because payment calls are timing out at a high rate.",
  "modelName": "llama3.1",
  "createdAt": "2026-05-16T06:13:00Z"
}
```

If Ollama is unavailable, the same collection stores fallback output with:

```json
{
  "modelName": "local-fallback"
}
```

## recommendations

```json
{
  "_id": "66471022d96a0a0e6bb9f106",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "summary": "Recommended recovery plan for checkout-service.",
  "actions": [
    "Fail over to the secondary payment provider.",
    "Drain unhealthy checkout pods and verify downstream latency."
  ],
  "preventiveMeasures": [
    "Add alert thresholds for payment dependency latency.",
    "Create or update a checkout-service payment timeout runbook."
  ],
  "modelName": "llama3.1",
  "createdAt": "2026-05-16T06:14:00Z"
}
```

If recommendations are generated without Ollama, the document stores:

```json
{
  "modelName": "local-fallback"
}
```

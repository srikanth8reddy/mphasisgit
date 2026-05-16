# Postman API Guide

This guide covers every REST API in the AI-Powered Incident Root Cause Analyzer backend.

Base URL:

```text
http://localhost:8080
```

Recommended Postman environment variables:

```text
baseUrl = http://localhost:8080
incidentId = set after Create Incident response
```

Common headers:

```text
Content-Type: application/json
Accept: application/json
```

## End-to-End Flow

1. Create an incident.
2. Copy the returned `id` into Postman variable `incidentId`.
3. Ingest one or more logs.
4. Ingest one or more alerts.
5. Ingest one or more metric documents.
6. Run root cause analysis.
7. Generate recommendations.
8. Get incident details.
9. Get incident summary.
10. Search incidents and logs.

## 1. Create Incident

Creates a new incident in the `incidents` collection.

```text
POST {{baseUrl}}/api/incidents
```

### Request Body

```json
{
  "title": "Checkout latency spike",
  "description": "Customers report failed payments and slow checkout.",
  "serviceName": "checkout-service",
  "severity": "CRITICAL",
  "occurredAt": "2026-05-16T06:10:00Z"
}
```

Allowed `severity` values:

```text
LOW, MEDIUM, HIGH, CRITICAL
```

### Success Response

Status: `201 Created`

```json
{
  "id": "66470f6fd96a0a0e6bb9f101",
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

### Postman Test Script

Use this in the Tests tab to save the incident id:

```javascript
const json = pm.response.json();
pm.environment.set("incidentId", json.id);
```

### Validation Error Example

Status: `400 Bad Request`

```json
{
  "timestamp": "2026-05-16T06:10:05Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/incidents",
  "validationErrors": {
    "title": "must not be blank",
    "severity": "must not be null"
  }
}
```

## 2. Ingest Log

Stores a log entry in the `incident_logs` collection for an existing incident.

```text
POST {{baseUrl}}/api/incidents/{{incidentId}}/logs
```

### Request Body

```json
{
  "serviceName": "checkout-service",
  "severity": "CRITICAL",
  "message": "Payment provider timeout after 5000ms for traceId=abc-123",
  "traceId": "abc-123",
  "host": "checkout-pod-7",
  "timestamp": "2026-05-16T06:11:30Z"
}
```

### Success Response

Status: `202 Accepted`

```json
{
  "id": "66470fa8d96a0a0e6bb9f102",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "collection": "incident_logs",
  "acceptedAt": "2026-05-16T06:11:35Z"
}
```

## 3. Ingest Alert

Stores an alert in the `incident_alerts` collection.

```text
POST {{baseUrl}}/api/incidents/{{incidentId}}/alerts
```

### Request Body

```json
{
  "alertName": "HighPaymentTimeoutRate",
  "serviceName": "checkout-service",
  "severity": "CRITICAL",
  "description": "Timeout rate exceeded 25% for 5 minutes.",
  "source": "prometheus",
  "triggeredAt": "2026-05-16T06:12:00Z"
}
```

### Success Response

Status: `202 Accepted`

```json
{
  "id": "66470fbcd96a0a0e6bb9f103",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "collection": "incident_alerts",
  "acceptedAt": "2026-05-16T06:12:05Z"
}
```

## 4. Ingest Metric

Stores a metric document in the `incident_metrics` collection.

```text
POST {{baseUrl}}/api/incidents/{{incidentId}}/metrics
```

### Request Body

```json
{
  "serviceName": "checkout-service",
  "metricName": "payment_timeout_rate",
  "unit": "percent",
  "baselineValue": 2.0,
  "currentValue": 28.5,
  "capturedAt": "2026-05-16T06:12:30Z",
  "dataPoints": [
    {
      "timestamp": "2026-05-16T06:08:00Z",
      "value": 2.1
    },
    {
      "timestamp": "2026-05-16T06:10:00Z",
      "value": 14.7
    },
    {
      "timestamp": "2026-05-16T06:12:00Z",
      "value": 28.5
    }
  ]
}
```

### Success Response

Status: `202 Accepted`

```json
{
  "id": "66470fd2d96a0a0e6bb9f104",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "collection": "incident_metrics",
  "acceptedAt": "2026-05-16T06:12:35Z"
}
```

## 5. Run Root Cause Analysis

Retrieves incident data, logs, alerts, and metrics from MongoDB, sends them to Spring AI `ChatClient`, stores structured analysis in `root_cause_analysis`, and returns the result.

```text
POST {{baseUrl}}/api/incidents/{{incidentId}}/analyze
```

### Request Body

No body required.

### Success Response

Status: `200 OK`

```json
{
  "id": "66471005d96a0a0e6bb9f105",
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
    "Validate payment provider health and recent network changes.",
    "Tune circuit breaker and timeout configuration."
  ],
  "incidentSummary": "Checkout is failing because payment calls are timing out at a high rate.",
  "createdAt": "2026-05-16T06:13:00Z"
}
```

### Local Fallback Behavior

If Ollama is not running, the selected model is not pulled, or the AI call fails, the API still returns a structured response generated by local deterministic logic.

Check the Spring Boot console after this API:

```text
source=llama3.1
```

means the response came from Ollama through Spring AI.

```text
source=local-fallback
```

means Ollama was unavailable and the backend generated deterministic fallback output.

## 6. Generate Recommendations

Generates and stores remediation recommendations in the `recommendations` collection. Run root cause analysis before calling this endpoint.

```text
POST {{baseUrl}}/api/incidents/{{incidentId}}/recommendations
```

### Request Body

No body required.

### Success Response

Status: `200 OK`

```json
{
  "id": "66471022d96a0a0e6bb9f106",
  "incidentId": "66470f6fd96a0a0e6bb9f101",
  "summary": "Recommended recovery plan for checkout-service: Payment provider dependency latency caused checkout request timeouts.",
  "actions": [
    "Fail over to the secondary payment provider.",
    "Validate payment provider health and recent network changes.",
    "Tune circuit breaker and timeout configuration."
  ],
  "preventiveMeasures": [
    "Add alert thresholds for leading indicators observed in this incident.",
    "Create or update a runbook for checkout-service.",
    "Review deployment controls and rollback readiness for the impacted service."
  ],
  "createdAt": "2026-05-16T06:14:00Z"
}
```

### Error If Analysis Was Not Run

Status: `404 Not Found`

```json
{
  "timestamp": "2026-05-16T06:14:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Run root cause analysis before recommendations for incident: 66470f6fd96a0a0e6bb9f101",
  "path": "/api/incidents/66470f6fd96a0a0e6bb9f101/recommendations",
  "validationErrors": null
}
```

## 7. Get Incident

Returns the incident document by id.

```text
GET {{baseUrl}}/api/incidents/{{incidentId}}
```

### Success Response

Status: `200 OK`

```json
{
  "id": "66470f6fd96a0a0e6bb9f101",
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

### Not Found Response

Status: `404 Not Found`

```json
{
  "timestamp": "2026-05-16T06:15:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Incident not found: bad-id",
  "path": "/api/incidents/bad-id",
  "validationErrors": null
}
```

## 8. Get Incident Summary

Returns the incident plus counts and latest generated analysis/recommendations.

```text
GET {{baseUrl}}/api/incidents/{{incidentId}}/summary
```

### Success Response

Status: `200 OK`

```json
{
  "incident": {
    "id": "66470f6fd96a0a0e6bb9f101",
    "title": "Checkout latency spike",
    "description": "Customers report failed payments and slow checkout.",
    "serviceName": "checkout-service",
    "severity": "CRITICAL",
    "status": "OPEN",
    "occurredAt": "2026-05-16T06:10:00Z",
    "createdAt": "2026-05-16T06:10:05Z",
    "updatedAt": "2026-05-16T06:10:05Z"
  },
  "logCount": 1,
  "alertCount": 1,
  "metricCount": 1,
  "latestAnalysis": {
    "id": "66471005d96a0a0e6bb9f105",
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
      "Validate payment provider health and recent network changes.",
      "Tune circuit breaker and timeout configuration."
    ],
    "incidentSummary": "Checkout is failing because payment calls are timing out at a high rate.",
    "createdAt": "2026-05-16T06:13:00Z"
  },
  "recommendations": [
    {
      "id": "66471022d96a0a0e6bb9f106",
      "incidentId": "66470f6fd96a0a0e6bb9f101",
      "summary": "Recommended recovery plan for checkout-service.",
      "actions": [
        "Fail over to the secondary payment provider.",
        "Validate payment provider health and recent network changes."
      ],
      "preventiveMeasures": [
        "Add alert thresholds for leading indicators observed in this incident.",
        "Create or update a runbook for checkout-service."
      ],
      "createdAt": "2026-05-16T06:14:00Z"
    }
  ]
}
```

## 9. Search Incidents And Logs

Searches incidents and logs by optional `serviceName` and `severity`.

```text
GET {{baseUrl}}/api/incidents/search?serviceName=checkout-service&severity=CRITICAL
```

### Query Parameters

| Parameter | Required | Example | Notes |
| --- | --- | --- | --- |
| `serviceName` | No | `checkout-service` | Case-insensitive exact match |
| `severity` | No | `CRITICAL` | `LOW`, `MEDIUM`, `HIGH`, `CRITICAL` |

### Success Response

Status: `200 OK`

```json
{
  "incidents": [
    {
      "id": "66470f6fd96a0a0e6bb9f101",
      "title": "Checkout latency spike",
      "description": "Customers report failed payments and slow checkout.",
      "serviceName": "checkout-service",
      "severity": "CRITICAL",
      "status": "OPEN",
      "occurredAt": "2026-05-16T06:10:00Z",
      "createdAt": "2026-05-16T06:10:05Z",
      "updatedAt": "2026-05-16T06:10:05Z"
    }
  ],
  "logs": [
    {
      "id": "66470fa8d96a0a0e6bb9f102",
      "incidentId": "66470f6fd96a0a0e6bb9f101",
      "serviceName": "checkout-service",
      "severity": "CRITICAL",
      "message": "Payment provider timeout after 5000ms for traceId=abc-123",
      "traceId": "abc-123",
      "host": "checkout-pod-7",
      "timestamp": "2026-05-16T06:11:30Z",
      "createdAt": "2026-05-16T06:11:35Z"
    }
  ]
}
```

### Search Variations

```text
GET {{baseUrl}}/api/incidents/search
GET {{baseUrl}}/api/incidents/search?serviceName=checkout-service
GET {{baseUrl}}/api/incidents/search?severity=HIGH
GET {{baseUrl}}/api/incidents/search?serviceName=checkout-service&severity=CRITICAL
```

### Invalid Severity Response

Status: `400 Bad Request`

```json
{
  "timestamp": "2026-05-16T06:16:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request parameter: severity",
  "path": "/api/incidents/search",
  "validationErrors": null
}
```

## Common Error Responses

### Incident Not Found

Status: `404 Not Found`

```json
{
  "timestamp": "2026-05-16T06:17:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Incident not found: 000000000000000000000000",
  "path": "/api/incidents/000000000000000000000000/logs",
  "validationErrors": null
}
```

### Generic Validation Failure

Status: `400 Bad Request`

```json
{
  "timestamp": "2026-05-16T06:18:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/incidents/66470f6fd96a0a0e6bb9f101/metrics",
  "validationErrors": {
    "metricName": "must not be blank",
    "currentValue": "must not be null"
  }
}
```

## Postman Collection Order

Create the requests in this order:

```text
01 - Create Incident
02 - Ingest Log
03 - Ingest Alert
04 - Ingest Metric
05 - Run Root Cause Analysis
06 - Generate Recommendations
07 - Get Incident
08 - Get Incident Summary
09 - Search By Service And Severity
10 - Search By Severity Only
```

# AI-Powered Incident Root Cause Analyzer

Backend-only Java Spring Boot microservice for incident creation, observability ingestion, AI-assisted root cause analysis, incident summaries, recommendations, and search.

## Tech Stack

- Java 17
- Spring Boot 3.x
- Maven
- MongoDB
- Spring AI `ChatClient`
- Optional Redis cache extension
- Optional Kafka event publishing extension
- REST APIs only
- Lombok

## Architecture

Package: `com.mphasis.incidentrca`

- `controller`: REST endpoints
- `service`: business logic, Mongo-backed retrieval context, AI orchestration
- `repository`: Spring Data MongoDB repositories
- `model`: MongoDB document entities and enums
- `dto`: request/response contracts
- `config`: AI prompt templates
- `exception`: global exception handling
- `util`: mapping helpers

## MongoDB Collections

- `incidents`
- `incident_logs`
- `incident_alerts`
- `incident_metrics`
- `root_cause_analysis`
- `recommendations`

## AI Behavior

The analysis flow retrieves the incident, logs, alerts, and metrics from MongoDB for the given `incidentId`, injects that context into Spring AI prompt templates, and asks `ChatClient` for structured output:

- `probableRootCause`
- `impactedService`
- `confidenceScore`
- `evidence`
- `recommendedActions`
- `incidentSummary`

The app is configured for free local AI using Ollama. If Ollama is not running, the selected model is not available, or the model call fails, the service stores a deterministic local fallback analysis so the backend remains runnable during local development.

## Prerequisites

- Java 17+
- Maven 3.9+
- MongoDB running locally on port `27017`
- Optional for real AI output: Ollama running locally on port `11434`

## Configuration

Default config lives in `src/main/resources/application.properties`.

```properties
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/incident_rca}
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_MODEL:llama3.1}
spring.ai.ollama.chat.options.temperature=0.2
spring.ai.retry.max-attempts=2
```

## Local AI Setup With Ollama

Install Ollama:

```text
https://ollama.com/download
```

Pull the default model:

```powershell
ollama pull llama3.1
```

Optional smaller model:

```powershell
ollama pull mistral
```

If you want to use `mistral`, set:

```powershell
$env:OLLAMA_MODEL="mistral"
```

Optionally override MongoDB:

```powershell
$env:MONGODB_URI="mongodb://localhost:27017/incident_rca"
```

## Run Locally

Start MongoDB, then run:

```powershell
mvn spring-boot:run
```

To use real local AI output, start Ollama before calling the analysis APIs. If Ollama is not installed or not running, the APIs still work with `local-fallback` output.

The service starts at:

```text
http://localhost:8080
```

Health check:

```text
GET http://localhost:8080/actuator/health
```

## API Endpoints

```text
POST /api/incidents
POST /api/incidents/{incidentId}/logs
POST /api/incidents/{incidentId}/alerts
POST /api/incidents/{incidentId}/metrics
POST /api/incidents/{incidentId}/analyze
POST /api/incidents/{incidentId}/recommendations
GET  /api/incidents/{incidentId}
GET  /api/incidents/{incidentId}/summary
GET  /api/incidents/search?serviceName=&severity=
```

## Example Flow

1. Create an incident with `POST /api/incidents`.
2. Copy the returned `id`.
3. Ingest logs, alerts, and metrics using that `incidentId`.
4. Run `POST /api/incidents/{incidentId}/analyze`.
5. Run `POST /api/incidents/{incidentId}/recommendations`.
6. Read the full summary with `GET /api/incidents/{incidentId}/summary`.

## Internal Performance Optimization

The public API endpoints remain unchanged. During root cause analysis, the service uses a bounded thread pool to fetch logs, alerts, and metrics from MongoDB in parallel before building the Spring AI prompt.

Thread pool defaults for parallel RCA context retrieval:

```text
corePoolSize=2
maxPoolSize=4
queueCapacity=50
threadNamePrefix=incident-analysis-
```

## Optional Kafka And Redis Extensions

Kafka and Redis support are included as disabled-by-default production extension points. They are not required for local review, Postman testing, MongoDB persistence, AI analysis, or fallback analysis.

Default flags:

```properties
app.redis.enabled=false
app.kafka.enabled=false
```

When Redis is enabled, `GET /api/incidents/{incidentId}/summary` can cache incident summaries for faster repeated reads. The cache is evicted when logs, alerts, metrics, RCA results, or recommendations change.

Enable Redis:

```powershell
$env:APP_REDIS_ENABLED="true"
$env:REDIS_HOST="localhost"
$env:REDIS_PORT="6379"
```

When Kafka is enabled, the service publishes optional events for incident creation and ingestion events. Existing REST APIs and MongoDB writes remain the source of truth.

Kafka topics:

```text
incident-events
incident-logs
incident-alerts
incident-metrics
```

Enable Kafka:

```powershell
$env:APP_KAFKA_ENABLED="true"
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"
```

If Redis or Kafka are not running, leave the flags as `false`; the application starts and works normally.

## AI Logging

The service logs whether analysis and recommendations are using Ollama through Spring AI or the local fallback.

For a real Ollama call, look for logs like:

```text
Fetched RCA context from MongoDB for incidentId=... logs=... alerts=... metrics=...
Sending RCA prompt to Spring AI provider. incidentId=... model=llama3.1
Received RCA response from Spring AI provider. incidentId=... model=llama3.1 responsePresent=true
RCA analysis saved for incidentId=... source=llama3.1
```

For local fallback, look for:

```text
AI analysis failed for incidentId=... Using local fallback. reason=...
Generating local fallback RCA analysis for incidentId=...
RCA analysis saved for incidentId=... source=local-fallback
```

Recommendations log the same pattern with `Sending recommendation prompt...` or `Generating local fallback recommendations...`.

## Postman API Documentation

Full end-to-end request and response documentation for every API is available here:

- [docs/postman-samples.md](docs/postman-samples.md)

It includes the recommended Postman environment variables, request order, request bodies, success responses, and common error responses.

## MongoDB Samples

- MongoDB documents: [docs/mongodb-samples.md](docs/mongodb-samples.md)

## Notes

- No frontend is included.
- No Python is required or used by the project.
- The service uses MongoDB as the main database for all incident and analysis data.
- Search currently supports incident and log filtering by `serviceName` and `severity`.

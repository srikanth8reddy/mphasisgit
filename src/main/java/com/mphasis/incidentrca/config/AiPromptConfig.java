package com.mphasis.incidentrca.config;

public final class AiPromptConfig {

    private AiPromptConfig() {
    }

    public static final String SYSTEM_PROMPT = """
            You are an expert SRE incident commander.
            Analyze incidents using only the supplied incident, logs, alerts, and metrics.
            Correlate timestamps, services, severity, repeated error patterns, alerts, and metric spikes.
            Return concise, production-ready remediation guidance.
            """;

    public static final String ROOT_CAUSE_TEMPLATE = """
            Analyze this incident and return structured output.

            Incident:
            {incident}

            Retrieved operational context from MongoDB:
            Logs:
            {logs}

            Alerts:
            {alerts}

            Metrics:
            {metrics}

            Required fields:
            probableRootCause, impactedService, confidenceScore from 0.0 to 1.0,
            evidence, recommendedActions, incidentSummary.
            """;

    public static final String RECOMMENDATION_TEMPLATE = """
            Generate incident recommendations from this latest root cause analysis.

            Incident:
            {incident}

            Root cause analysis:
            {analysis}

            Return an operational summary, immediate actions, and preventive measures.
            """;
}

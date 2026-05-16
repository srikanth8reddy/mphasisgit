package com.mphasis.incidentrca.service;

import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Slf4j
@Service
public class AiProviderHealthService {

    private final RestClient restClient;
    private final String baseUrl;

    public AiProviderHealthService(RestClient.Builder restClientBuilder,
                                   @Value("${spring.ai.ollama.base-url:http://localhost:11434}") String baseUrl) {
        this.restClient = restClientBuilder.build();
        this.baseUrl = baseUrl;
    }

    public boolean isOllamaAvailable() {
        String tagsUrl = baseUrl + "/api/tags";
        try {
            HttpStatusCode statusCode = restClient.get()
                    .uri(URI.create(tagsUrl))
                    .retrieve()
                    .toBodilessEntity()
                    .getStatusCode();
            boolean available = statusCode.is2xxSuccessful();
            log.info("Ollama availability check url={} available={} status={}", tagsUrl, available, statusCode.value());
            return available;
        } catch (RestClientException ex) {
            log.warn("Ollama availability check failed url={}. Using local fallback. reason={}", tagsUrl, ex.getMessage());
            return false;
        }
    }
}

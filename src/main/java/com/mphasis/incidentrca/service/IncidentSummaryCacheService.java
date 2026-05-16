package com.mphasis.incidentrca.service;

import com.mphasis.incidentrca.dto.IncidentSummaryResponse;
import java.time.Duration;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class IncidentSummaryCacheService {

    private static final String SUMMARY_KEY_PREFIX = "incident-summary:";

    private final Optional<RedisTemplate<String, Object>> redisTemplate;
    private final boolean redisEnabled;
    private final Duration summaryTtl;

    public IncidentSummaryCacheService(ObjectProvider<RedisTemplate<String, Object>> redisTemplateProvider,
                                       @Value("${app.redis.enabled:false}") boolean redisEnabled,
                                       @Value("${app.redis.summary-ttl-seconds:300}") long summaryTtlSeconds) {
        this.redisTemplate = Optional.ofNullable(redisTemplateProvider.getIfAvailable());
        this.redisEnabled = redisEnabled;
        this.summaryTtl = Duration.ofSeconds(summaryTtlSeconds);
    }

    public Optional<IncidentSummaryResponse> getSummary(String incidentId) {
        if (!isEnabled()) {
            return Optional.empty();
        }
        try {
            Object cached = redisTemplate.get().opsForValue().get(key(incidentId));
            if (cached instanceof IncidentSummaryResponse response) {
                log.info("Redis cache hit for incident summary incidentId={}", incidentId);
                return Optional.of(response);
            }
        } catch (RuntimeException ex) {
            log.warn("Redis summary cache read failed incidentId={} reason={}", incidentId, ex.getMessage());
        }
        log.info("Redis cache miss for incident summary incidentId={}", incidentId);
        return Optional.empty();
    }

    public void cacheSummary(String incidentId, IncidentSummaryResponse summary) {
        if (!isEnabled()) {
            return;
        }
        try {
            redisTemplate.get().opsForValue().set(key(incidentId), summary, summaryTtl);
            log.info("Redis cached incident summary incidentId={} ttlSeconds={}", incidentId, summaryTtl.toSeconds());
        } catch (RuntimeException ex) {
            log.warn("Redis summary cache write failed incidentId={} reason={}", incidentId, ex.getMessage());
        }
    }

    public void evictSummary(String incidentId) {
        if (!isEnabled()) {
            return;
        }
        try {
            redisTemplate.get().delete(key(incidentId));
            log.info("Redis evicted incident summary incidentId={}", incidentId);
        } catch (RuntimeException ex) {
            log.warn("Redis summary cache eviction failed incidentId={} reason={}", incidentId, ex.getMessage());
        }
    }

    private boolean isEnabled() {
        return redisEnabled && redisTemplate.isPresent();
    }

    private String key(String incidentId) {
        return SUMMARY_KEY_PREFIX + incidentId;
    }
}

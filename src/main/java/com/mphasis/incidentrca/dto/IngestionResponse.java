package com.mphasis.incidentrca.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class IngestionResponse {
    private String id;
    private String incidentId;
    private String collection;
    private Instant acceptedAt;
}

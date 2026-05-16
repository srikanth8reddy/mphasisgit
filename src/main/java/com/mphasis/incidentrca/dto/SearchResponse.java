package com.mphasis.incidentrca.dto;

import com.mphasis.incidentrca.model.IncidentLog;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchResponse {
    private List<IncidentResponse> incidents;
    private List<IncidentLog> logs;
}

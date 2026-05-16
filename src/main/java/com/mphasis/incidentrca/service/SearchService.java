package com.mphasis.incidentrca.service;

import com.mphasis.incidentrca.dto.SearchResponse;
import com.mphasis.incidentrca.model.Incident;
import com.mphasis.incidentrca.model.IncidentLog;
import com.mphasis.incidentrca.model.Severity;
import com.mphasis.incidentrca.repository.IncidentLogRepository;
import com.mphasis.incidentrca.repository.IncidentRepository;
import com.mphasis.incidentrca.util.IncidentMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final IncidentRepository incidentRepository;
    private final IncidentLogRepository logRepository;

    public SearchResponse search(String serviceName, Severity severity) {
        List<Incident> incidents;
        List<IncidentLog> logs;

        boolean hasService = StringUtils.hasText(serviceName);
        boolean hasSeverity = severity != null;

        if (hasService && hasSeverity) {
            incidents = incidentRepository.findByServiceNameIgnoreCaseAndSeverity(serviceName, severity);
            logs = logRepository.findByServiceNameIgnoreCaseAndSeverity(serviceName, severity);
        } else if (hasService) {
            incidents = incidentRepository.findByServiceNameIgnoreCase(serviceName);
            logs = logRepository.findByServiceNameIgnoreCase(serviceName);
        } else if (hasSeverity) {
            incidents = incidentRepository.findBySeverity(severity);
            logs = logRepository.findBySeverity(severity);
        } else {
            incidents = incidentRepository.findAll();
            logs = List.of();
        }

        return SearchResponse.builder()
                .incidents(incidents.stream().map(IncidentMapper::toIncidentResponse).toList())
                .logs(logs)
                .build();
    }
}

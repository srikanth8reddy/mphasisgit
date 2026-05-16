package com.mphasis.incidentrca.controller;

import com.mphasis.incidentrca.dto.CreateIncidentRequest;
import com.mphasis.incidentrca.dto.IncidentResponse;
import com.mphasis.incidentrca.dto.IncidentSummaryResponse;
import com.mphasis.incidentrca.dto.RecommendationResponse;
import com.mphasis.incidentrca.dto.RootCauseAnalysisResponse;
import com.mphasis.incidentrca.dto.SearchResponse;
import com.mphasis.incidentrca.model.Severity;
import com.mphasis.incidentrca.service.AnalysisService;
import com.mphasis.incidentrca.service.IncidentService;
import com.mphasis.incidentrca.service.RecommendationService;
import com.mphasis.incidentrca.service.SearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;
    private final AnalysisService analysisService;
    private final RecommendationService recommendationService;
    private final SearchService searchService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse createIncident(@Valid @RequestBody CreateIncidentRequest request) {
        return incidentService.createIncident(request);
    }

    @PostMapping("/{incidentId}/analyze")
    public RootCauseAnalysisResponse analyze(@PathVariable String incidentId) {
        return analysisService.analyze(incidentId);
    }

    @PostMapping("/{incidentId}/recommendations")
    public RecommendationResponse generateRecommendations(@PathVariable String incidentId) {
        return recommendationService.generate(incidentId);
    }

    @GetMapping("/{incidentId}")
    public IncidentResponse getIncident(@PathVariable String incidentId) {
        return incidentService.getIncident(incidentId);
    }

    @GetMapping("/{incidentId}/summary")
    public IncidentSummaryResponse getSummary(@PathVariable String incidentId) {
        return incidentService.getSummary(incidentId);
    }

    @GetMapping("/search")
    public SearchResponse search(@RequestParam(required = false) String serviceName,
                                 @RequestParam(required = false) Severity severity) {
        return searchService.search(serviceName, severity);
    }
}

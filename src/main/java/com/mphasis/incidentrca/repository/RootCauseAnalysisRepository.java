package com.mphasis.incidentrca.repository;

import com.mphasis.incidentrca.model.RootCauseAnalysis;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RootCauseAnalysisRepository extends MongoRepository<RootCauseAnalysis, String> {
    List<RootCauseAnalysis> findByIncidentIdOrderByCreatedAtDesc(String incidentId);
    Optional<RootCauseAnalysis> findFirstByIncidentIdOrderByCreatedAtDesc(String incidentId);
}

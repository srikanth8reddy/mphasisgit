package com.mphasis.incidentrca.repository;

import com.mphasis.incidentrca.model.Recommendation;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RecommendationRepository extends MongoRepository<Recommendation, String> {
    List<Recommendation> findByIncidentIdOrderByCreatedAtDesc(String incidentId);
}

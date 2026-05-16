package com.mphasis.incidentrca.repository;

import com.mphasis.incidentrca.model.IncidentMetric;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IncidentMetricRepository extends MongoRepository<IncidentMetric, String> {
    List<IncidentMetric> findByIncidentIdOrderByCapturedAtDesc(String incidentId);
    List<IncidentMetric> findTop50ByIncidentIdOrderByCapturedAtDesc(String incidentId);
    long countByIncidentId(String incidentId);
}

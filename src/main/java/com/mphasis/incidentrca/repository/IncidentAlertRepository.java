package com.mphasis.incidentrca.repository;

import com.mphasis.incidentrca.model.IncidentAlert;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IncidentAlertRepository extends MongoRepository<IncidentAlert, String> {
    List<IncidentAlert> findByIncidentIdOrderByTriggeredAtDesc(String incidentId);
    List<IncidentAlert> findTop50ByIncidentIdOrderByTriggeredAtDesc(String incidentId);
    long countByIncidentId(String incidentId);
}

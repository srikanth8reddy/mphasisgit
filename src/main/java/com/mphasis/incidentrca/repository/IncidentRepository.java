package com.mphasis.incidentrca.repository;

import com.mphasis.incidentrca.model.Incident;
import com.mphasis.incidentrca.model.Severity;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IncidentRepository extends MongoRepository<Incident, String> {
    List<Incident> findByServiceNameIgnoreCase(String serviceName);
    List<Incident> findBySeverity(Severity severity);
    List<Incident> findByServiceNameIgnoreCaseAndSeverity(String serviceName, Severity severity);
}

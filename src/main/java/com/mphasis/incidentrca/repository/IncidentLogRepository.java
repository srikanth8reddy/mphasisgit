package com.mphasis.incidentrca.repository;

import com.mphasis.incidentrca.model.IncidentLog;
import com.mphasis.incidentrca.model.Severity;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IncidentLogRepository extends MongoRepository<IncidentLog, String> {
    List<IncidentLog> findByIncidentIdOrderByTimestampDesc(String incidentId);
    List<IncidentLog> findTop50ByIncidentIdOrderByTimestampDesc(String incidentId);
    List<IncidentLog> findByServiceNameIgnoreCase(String serviceName);
    List<IncidentLog> findBySeverity(Severity severity);
    List<IncidentLog> findByServiceNameIgnoreCaseAndSeverity(String serviceName, Severity severity);
    long countByIncidentId(String incidentId);
}

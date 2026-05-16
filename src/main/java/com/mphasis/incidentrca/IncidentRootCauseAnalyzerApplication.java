package com.mphasis.incidentrca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@EnableMongoAuditing
@SpringBootApplication
public class IncidentRootCauseAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentRootCauseAnalyzerApplication.class, args);
    }
}

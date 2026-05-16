package com.mphasis.incidentrca.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "recommendations")
public class Recommendation {
    @Id
    private String id;

    @Indexed
    private String incidentId;

    private String summary;
    private List<String> actions = new ArrayList<>();
    private List<String> preventiveMeasures = new ArrayList<>();
    private String modelName;

    @CreatedDate
    private Instant createdAt;
}

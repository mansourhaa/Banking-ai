package org.example.banking.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RecommendationResponse {
    private Long id;
    private String titre;
    private String description;
    private String type;
    private LocalDateTime dateCreation;
    private boolean read;
}

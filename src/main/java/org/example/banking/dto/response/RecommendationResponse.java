package org.example.banking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {
    private Long          id;
    private String        titre;
    private String        description;  // ✅ champ manquant
    private String        type;
    private LocalDateTime dateCreation; // ✅ pas createdAt
    private boolean       read;         // ✅ champ manquant
}
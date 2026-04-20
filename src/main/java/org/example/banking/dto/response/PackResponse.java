package org.example.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PackResponse {
    private Long       id;
    private String     nom;
    private String     description;
    private BigDecimal prixMensuel;
    private String     typeCarte;
    private Integer    virementsGratuitsParMois;
    private BigDecimal plafondVirementJour;
    private Double     tauxPreferentielPret;
    private Double     tauxEpargneBoost;
    private BigDecimal decouvertAutorise;
    private String     servicesInclus;
    private Boolean    actif;
    private String     couleurBadge;
    private LocalDateTime createdAt;
}
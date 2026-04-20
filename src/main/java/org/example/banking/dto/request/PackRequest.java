package org.example.banking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PackRequest {

    @NotBlank(message = "Le nom est requis")
    private String nom;

    private String description;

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
}
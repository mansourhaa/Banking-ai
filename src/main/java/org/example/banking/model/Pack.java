package org.example.banking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "packs")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Pack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "prix_mensuel", precision = 10, scale = 2)
    private BigDecimal prixMensuel;

    @Column(name = "type_carte")
    private String typeCarte;                 // CLASSIC | GOLD | PLATINUM

    @Column(name = "virements_gratuits_par_mois")
    private Integer virementsGratuitsParMois;

    @Column(name = "plafond_virement_jour", precision = 10, scale = 2)
    private BigDecimal plafondVirementJour;

    @Column(name = "taux_preferentiel_pret")
    private Double tauxPreferentielPret;       // ex: 7.5 (%)

    @Column(name = "taux_epargne_boost")
    private Double tauxEpargneBoost;           // ex: 3.5 (%)

    @Column(name = "decouvert_autorise", precision = 10, scale = 2)
    private BigDecimal decouvertAutorise;

    @Column(name = "services_inclus", columnDefinition = "TEXT")
    private String servicesInclus;             // ex: "Assurance voyage, Conciergerie"

    @Builder.Default
    private Boolean actif = true;             // visible par les clients

    @Column(name = "couleur_badge")
    private String couleurBadge;              // ex: "#1a5c4a"

    @Builder.Default
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
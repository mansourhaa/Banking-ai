package org.example.banking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long       userId;      // ✅ ajouté
    private Long       accountId;
    private BigDecimal montant;
    private String     type;

    @Builder.Default
    private String categorie = "AUTRE";

    private String description;

    @Builder.Default
    private LocalDateTime date = LocalDateTime.now();
}
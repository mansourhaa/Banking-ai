package org.example.banking.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "account_number")
    private String accountNumber; // ✅ accountNumber

    @Builder.Default
    private String type = "COURANT";

    @Builder.Default
    private BigDecimal solde = BigDecimal.ZERO;

    @Builder.Default
    private String devise = "TND";

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
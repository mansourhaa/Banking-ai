package org.example.banking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long   userId;      // ✅ ajouté
    private String userEmail;
    private String action;
    private String ipAddress;   // ✅ ajouté

    @Column(columnDefinition = "TEXT")
    private String details;

    @Builder.Default
    private String status = "SUCCESS";

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
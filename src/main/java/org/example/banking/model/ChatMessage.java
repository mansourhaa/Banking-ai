package org.example.banking.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long   userId;

    @Column(columnDefinition = "TEXT")
    private String content;

    private String role;

    @Builder.Default
    private String langue = "FR";

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
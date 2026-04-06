package org.example.banking.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private String token;
    private String refreshToken;
    private Long   userId;
    private String email;
    private String nom;
    private String langue;
    private String message;
    private String createdAt;
    private String role;
}
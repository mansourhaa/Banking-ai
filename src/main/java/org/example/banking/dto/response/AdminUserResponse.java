package org.example.banking.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponse {
    private Long          id;
    private String        nom;
    private String        email;
    private String        role;
    private String        langue;
    private String        ville;
    private LocalDateTime createdAt;
}
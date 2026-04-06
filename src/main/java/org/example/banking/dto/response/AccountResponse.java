package org.example.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AccountResponse {
    private Long id;
    private String accountNumber;
    private String type;
    private BigDecimal solde;
    private String devise;
    private LocalDateTime createdAt;
}

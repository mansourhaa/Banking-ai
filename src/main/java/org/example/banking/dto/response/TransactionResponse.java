package org.example.banking.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private Long accountId;
    private BigDecimal montant;
    private String type;
    private String categorie;
    private String description;
    private LocalDateTime date;
}

package org.example.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRequest {
    private String userId;
    private String langue;
    private String userMessage;
    private BigDecimal totalBalance;
    private BigDecimal income30d;
    private BigDecimal expenses30d;
    private BigDecimal avgBalance30d;
    private BigDecimal savingsRate;
    private long transfersToday;
    private String topSpendingCategory;
}
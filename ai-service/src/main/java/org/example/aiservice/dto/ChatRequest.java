package org.example.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {
    private String userId;
    private String langue;
    private String userMessage;
    private BigDecimal totalBalance;
    private BigDecimal income30d;
    private BigDecimal expenses30d;
    private BigDecimal avgBalance30d;
    private BigDecimal savingsRate;
    private Integer transfersToday;        // ← ADD THIS!
    private String topSpendingCategory;
    private List<MessageHistory> history;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessageHistory {
        private String role;
        private String content;
    }
}
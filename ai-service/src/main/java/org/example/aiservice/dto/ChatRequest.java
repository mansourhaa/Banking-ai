package org.example.aiservice.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ChatRequest {
    private String     userMessage;
    private String     langue;
    private BigDecimal totalBalance;
    private BigDecimal income30d;
    private BigDecimal expenses30d;
    private BigDecimal savingsRate;
    private String     topSpendingCategory;
    private Integer    transfersToday;
    private List<HistoryMessage> history;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class HistoryMessage {
        private String role;    // user | assistant
        private String content;
    }
}
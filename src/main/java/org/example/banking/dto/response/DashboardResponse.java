package org.example.banking.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DashboardResponse {
    private double totalBalance;
    private double income;
    private double expenses;
    private double savingsRate;
    private String topCategory;
}

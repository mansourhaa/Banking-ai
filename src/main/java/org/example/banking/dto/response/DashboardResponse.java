package org.example.banking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private BigDecimal          totalBalance;
    private BigDecimal          totalIncome;
    private BigDecimal          totalExpenses;
    private double              savingsRate;
    private String              dominantCategory;
    private int                 numberOfAccounts;
    private List<Map<String, Object>> recentTransactions;
}
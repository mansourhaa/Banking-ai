package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import org.example.banking.dto.response.DashboardResponse;
import org.example.banking.model.Account;
import org.example.banking.repository.AccountRepository;
import org.example.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public DashboardResponse getDashboard(Long userId) {

        // 1. Total balance
        List<Account> accounts = accountRepository.findByUserId(userId);
        double totalBalance = accounts.stream()
                .mapToDouble(a -> a.getSolde().doubleValue())
                .sum();

        // 2. Income
        Double income = transactionRepository.sumMontantByUserIdAndType(userId, "CREDIT");
        if (income == null) income = 0.0;

        // 3. Expenses
        Double expenses = transactionRepository.sumMontantByUserIdAndType(userId, "DEBIT");
        if (expenses == null) expenses = 0.0;

        // 4. Savings rate
        double savingsRate = income > 0 ? ((income - expenses) / income) * 100 : 0;

        // 5. Top category
        String topCategory = transactionRepository.findTopCategoryByUserId(userId);
        if (topCategory == null) topCategory = "N/A";

        return DashboardResponse.builder()
                .totalBalance(totalBalance)
                .income(income)
                .expenses(expenses)
                .savingsRate(Math.round(savingsRate * 10.0) / 10.0)
                .topCategory(topCategory)
                .build();
    }
}
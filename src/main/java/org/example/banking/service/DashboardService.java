package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.AccountDAO;
import org.example.banking.dao.TransactionDAO;
import org.example.banking.dto.response.DashboardResponse;
import org.example.banking.model.Account;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AccountDAO     accountDAO;
    private final TransactionDAO transactionDAO;

    public DashboardResponse getDashboard(Long userId) {

        // 1. Comptes du client
        List<Account> accounts = accountDAO.findByUserId(userId);

        // 2. Solde total
        BigDecimal totalBalance = accounts.stream()
                .map(Account::getSolde)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Revenus et dépenses via repository natif
        Double incomeRaw  = transactionDAO
                .sumMontantByUserIdAndType(userId, "CREDIT");
        Double expenseRaw = transactionDAO
                .sumMontantByUserIdAndType(userId, "DEBIT");

        // ✅ Conversion safe double → BigDecimal
        BigDecimal totalIncome   = BigDecimal.valueOf(
                incomeRaw  != null ? incomeRaw  : 0.0);
        BigDecimal totalExpenses = BigDecimal.valueOf(
                expenseRaw != null ? expenseRaw : 0.0);

        // 4. Taux d'épargne — ✅ double pas BigDecimal
        double savingsRate = 0.0;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = totalIncome
                    .subtract(totalExpenses)
                    .divide(totalIncome, 4,
                            java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue(); // ✅ BigDecimal → double
        }

        // 5. Catégorie dominante
        String dominantCategory = transactionDAO
                .findTopCategoryByUserId(userId);
        if (dominantCategory == null) dominantCategory = "Aucune";

        // 6. Transactions récentes (pour AMIR context)
        List<Object> recentTxns = transactionDAO
                .findByUserIdOrderByDateDesc(userId)
                .stream()
                .limit(5)
                .collect(Collectors.toList());

        return DashboardResponse.builder()
                .totalBalance(totalBalance)
                .totalIncome(totalIncome)
                .totalExpenses(totalExpenses)
                .savingsRate(savingsRate)       // ✅ double
                .dominantCategory(dominantCategory)
                .numberOfAccounts(accounts.size())
                .build();
    }

    // Contexte financier pour AMIR chatbot
    public java.util.Map<String, Object> getFinancialContext(Long userId) {
        DashboardResponse d = getDashboard(userId);

        java.util.Map<String, Object> ctx = new java.util.HashMap<>();
        ctx.put("solde_total",    d.getTotalBalance());
        ctx.put("revenus_mois",   d.getTotalIncome());
        ctx.put("depenses_mois",  d.getTotalExpenses());
        ctx.put("taux_epargne",   d.getSavingsRate());
        ctx.put("categorie_top",  d.getDominantCategory());
        ctx.put("nb_comptes",     d.getNumberOfAccounts());
        return ctx;
    }
}
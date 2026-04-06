package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.response.RecommendationResponse;
import org.example.banking.model.Recommendation;
import org.example.banking.model.Transaction;
import org.example.banking.repository.AccountRepository;
import org.example.banking.repository.RecommendationRepository;
import org.example.banking.repository.TransactionRepository;
import org.example.banking.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    // ── Get current logged-in user id ──────────────────────────────────────
    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    public List<RecommendationResponse> generateRecommendations() {
        Long userId = getCurrentUserId();

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime thirtyDaysAgo = now.minusDays(30);

        // Use the queries we have in TransactionRepository
        List<Transaction> transactions = transactionRepository
                .findByUserIdOrderByDateDesc(userId);

        // Filter last 30 days in memory
        List<Transaction> recent = transactions.stream()
                .filter(t -> t.getDate().isAfter(thirtyDaysAgo))
                .collect(Collectors.toList());

        BigDecimal income30d = recent.stream()
                .filter(t -> "CREDIT".equals(t.getType()))
                .map(Transaction::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expenses30d = recent.stream()
                .filter(t -> "DEBIT".equals(t.getType()))
                .map(Transaction::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalBalance = accountRepository.findByUserId(userId)
                .stream()
                .map(a -> a.getSolde())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long transfersToday = recent.stream()
                .filter(t -> t.getDate().isAfter(now.toLocalDate().atStartOfDay()))
                .filter(t -> "VIREMENT".equals(t.getType()))
                .count();

        // Savings rate
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (income30d.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = income30d.subtract(expenses30d)
                    .divide(income30d, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }

        // ── Build recommendations ─────────────────────────────────────────
        List<Recommendation> recommendations = new ArrayList<>();

        // Rule 1: High balance → suggest savings account
        if (totalBalance.compareTo(new BigDecimal("5000")) > 0) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Ouvrir un compte épargne")
                    .description("Votre solde total est de " +
                            totalBalance.setScale(2, RoundingMode.HALF_UP) +
                            " TND. Placez une partie dans un compte épargne pour générer des intérêts jusqu'à 4.5% par an.")
                    .type("SAVINGS")
                    .build());
        }

        // Rule 2: Expenses > Income → budget advice
        if (expenses30d.compareTo(income30d) > 0
                && income30d.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Attention à vos dépenses!")
                    .description("Ce mois-ci vos dépenses (" +
                            expenses30d.setScale(2, RoundingMode.HALF_UP) +
                            " TND) dépassent vos revenus (" +
                            income30d.setScale(2, RoundingMode.HALF_UP) +
                            " TND). Réduisez vos dépenses non essentielles.")
                    .type("BUDGET")
                    .build());
        }

        // Rule 3: Low savings rate
        if (savingsRate.compareTo(new BigDecimal("10")) < 0
                && income30d.compareTo(BigDecimal.ZERO) > 0) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Améliorez votre taux d'épargne")
                    .description("Votre taux d'épargne est de " +
                            savingsRate.setScale(1, RoundingMode.HALF_UP) +
                            "%. Essayez d'épargner au moins 20% de vos revenus.")
                    .type("SAVINGS")
                    .build());
        }

        // Rule 4: Frequent transfers
        if (transfersToday >= 3) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Pack virements illimités")
                    .description("Vous effectuez " + transfersToday +
                            " virements aujourd'hui. Notre pack Premium offre des virements illimités sans frais.")
                    .type("TRANSFER")
                    .build());
        }

        // Rule 5: Very high balance → investment
        if (totalBalance.compareTo(new BigDecimal("20000")) > 0) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Opportunité d'investissement DAT")
                    .description("Avec un solde de " +
                            totalBalance.setScale(2, RoundingMode.HALF_UP) +
                            " TND, un Dépôt À Terme 12 mois à 6% vous rapporterait " +
                            totalBalance.multiply(new BigDecimal("0.06"))
                                    .setScale(2, RoundingMode.HALF_UP) + " TND.")
                    .type("INVESTMENT")
                    .build());
        }

        // Rule 6: Good savings rate
        if (savingsRate.compareTo(new BigDecimal("30")) > 0) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Excellent taux d'épargne!")
                    .description("Félicitations! Votre taux d'épargne est de " +
                            savingsRate.setScale(1, RoundingMode.HALF_UP) +
                            "%. Pensez à diversifier vos placements.")
                    .type("INVESTMENT")
                    .build());
        }

        // Rule 7: No income
        if (income30d.compareTo(BigDecimal.ZERO) == 0) {
            recommendations.add(Recommendation.builder()
                    .userId(userId)
                    .titre("Aucun revenu ce mois")
                    .description("Nous n'avons détecté aucun crédit ce mois-ci. " +
                            "Assurez-vous que vos revenus sont domiciliés sur ce compte.")
                    .type("GENERAL")
                    .build());
        }

        // ── Save fresh recommendations ────────────────────────────────────
        recommendationRepository.deleteByUserId(userId);
        if (!recommendations.isEmpty()) {
            recommendationRepository.saveAll(recommendations);
        }

        return recommendationRepository
                .findByUserIdOrderByDateCreationDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<RecommendationResponse> getMyRecommendations() {
        Long userId = getCurrentUserId();
        return recommendationRepository
                .findByUserIdOrderByDateCreationDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private RecommendationResponse toResponse(Recommendation r) {
        return RecommendationResponse.builder()
                .id(r.getId())
                .titre(r.getTitre())
                .description(r.getDescription())
                .type(r.getType())
                .dateCreation(r.getDateCreation())
                .read(r.isRead())
                .build();
    }
}
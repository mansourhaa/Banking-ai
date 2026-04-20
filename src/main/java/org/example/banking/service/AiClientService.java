package org.example.banking.service;

import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.request.ChatMessageRequest;
import org.example.banking.dto.response.ChatMessageResponse;
import org.example.banking.dto.response.DashboardResponse;
import org.example.banking.dao.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AiClientService {

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    private final RestTemplate     restTemplate;
    private final DashboardService dashboardService;
    private final UserRepository   userRepository;

    public AiClientService(DashboardService dashboardService,
                           UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository   = userRepository;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(120_000);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * Main method: sends message + financial context + optional loan params
     * to the AI service and returns a fully enriched ChatMessageResponse.
     */
    public ChatMessageResponse getAiResponse(ChatMessageRequest request,
                                             List<Map<String, String>> history) {
        try {
            String email = SecurityContextHolder.getContext()
                    .getAuthentication().getName();

            Long userId = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"))
                    .getId();

            DashboardResponse dashboard = dashboardService.getDashboard(userId);

            // ── Build request payload ──────────────────────────────────────
            Map<String, Object> payload = new HashMap<>();
            payload.put("userMessage",         request.getMessage());
            payload.put("langue",              request.getLangue());
            payload.put("totalBalance",        dashboard.getTotalBalance());
            payload.put("income30d",           dashboard.getTotalIncome());
            payload.put("expenses30d",         dashboard.getTotalExpenses());
            payload.put("savingsRate",         dashboard.getSavingsRate());
            payload.put("topSpendingCategory", dashboard.getDominantCategory());
            payload.put("transfersToday",      0);
            payload.put("history",             history);

            // ── Include loan params when button was clicked ────────────────
            Boolean isLoan = Boolean.TRUE.equals(request.getIsLoanSimulation());
            if (isLoan && request.getLoanAmount() != null) {
                double P    = request.getLoanAmount();
                int    n    = request.getLoanYears()    != null ? request.getLoanYears()    : 5;
                double rate = request.getLoanAnnualRate() != null ? request.getLoanAnnualRate() : 8.0;

                // Annuité constante: M = P * r / (1 - (1+r)^-n)
                double r       = rate / 100.0 / 12.0;
                int    months  = n * 12;
                double monthly = P * r / (1 - Math.pow(1 + r, -months));
                double total   = monthly * months;

                Map<String, Object> loanData = new HashMap<>();
                loanData.put("isLoanSimulation", true);
                loanData.put("loanAmount",       P);
                loanData.put("loanYears",        n);
                loanData.put("loanAnnualRate",   rate);
                loanData.put("loanType",         request.getLoanType() != null ? request.getLoanType() : "Personal");
                loanData.put("monthlyPayment",   Math.round(monthly * 100.0) / 100.0);
                loanData.put("totalCost",        Math.round(total   * 100.0) / 100.0);
                loanData.put("totalInterest",    Math.round((total - P) * 100.0) / 100.0);
                payload.put("loanSimulation", loanData);
            }

            log.info("Sending to AI service: {}", request.getMessage());

            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(
                    aiServiceUrl + "/ai/chat",
                    payload,
                    Map.class
            );

            if (response == null || response.get("message") == null) {
                return buildFallback(request.getLangue());
            }

            log.info("AI response received. intent={}, sentiment={}",
                    response.get("intent"), response.get("sentiment"));

            // ── Map full AI response → ChatMessageResponse ─────────────────
            ChatMessageResponse result = ChatMessageResponse.builder()
                    .role("assistant")
                    .content((String) response.get("message"))
                    .langue(request.getLangue())
                    .intent((String) response.get("intent"))
                    .sentiment((String) response.get("sentiment"))
                    .financialProfile((String) response.get("financialProfile"))
                    .isCredit(Boolean.TRUE.equals(response.get("isCredit"))
                            || isLoan)
                    .build();

            // Parse health score safely
            Object scoreObj = response.get("healthScore");
            if (scoreObj instanceof Number) {
                result.setHealthScore(((Number) scoreObj).intValue());
            }

            // ── Build LoanResult card ──────────────────────────────────────
            if (Boolean.TRUE.equals(result.getIsCredit())) {
                ChatMessageResponse.LoanResult loan =
                        buildLoanResult(response, request);
                result.setLoanParams(loan);
            }

            return result;

        } catch (Exception e) {
            log.error("AI Service error: {}", e.getMessage());
            return buildFallback(request.getLangue());
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private ChatMessageResponse.LoanResult buildLoanResult(
            Map<String, Object> aiResponse,
            ChatMessageRequest  request) {

        // Prefer the AI service's loanParams, fallback to our own calculation
        @SuppressWarnings("unchecked")
        Map<String, Object> lp = (Map<String, Object>) aiResponse.get("loanParams");

        ChatMessageResponse.LoanResult.LoanResultBuilder b =
                ChatMessageResponse.LoanResult.builder();

        if (lp != null) {
            b.amount(        toDouble(lp.get("amount")))
                    .durationYears( toInt(   lp.get("durationYears")))
                    .annualRate(    toDouble(lp.get("annualRate")))
                    .monthlyPayment(toDouble(lp.get("monthlyPayment")))
                    .totalCost(     toDouble(lp.get("totalCost")))
                    .totalInterest( toDouble(lp.get("totalInterest")))
                    .loanType(      lp.get("loanType") != null
                            ? (String) lp.get("loanType") : null);
        } else if (Boolean.TRUE.equals(request.getIsLoanSimulation())
                && request.getLoanAmount() != null) {
            // Recalculate from request params
            double P      = request.getLoanAmount();
            int    years  = request.getLoanYears()     != null ? request.getLoanYears()     : 5;
            double rate   = request.getLoanAnnualRate() != null ? request.getLoanAnnualRate(): 8.0;
            double r      = rate / 100.0 / 12.0;
            int    months = years * 12;
            double monthly = P * r / (1 - Math.pow(1 + r, -months));
            double total   = monthly * months;

            b.amount(        P)
                    .durationYears( years)
                    .annualRate(    rate)
                    .monthlyPayment(Math.round(monthly * 100.0) / 100.0)
                    .totalCost(     Math.round(total   * 100.0) / 100.0)
                    .totalInterest( Math.round((total - P) * 100.0) / 100.0)
                    .loanType(      request.getLoanType());
        }

        return b.build();
    }

    private ChatMessageResponse buildFallback(String langue) {
        String msg = switch (langue != null ? langue : "FR") {
            case "AR" -> "عذراً، الخدمة غير متاحة حالياً. يرجى المحاولة مجدداً.";
            case "EN" -> "Sorry, AI service is temporarily unavailable. Please try again.";
            default   -> "Désolé, le service IA est temporairement indisponible. Veuillez réessayer.";
        };
        return ChatMessageResponse.builder()
                .role("assistant")
                .content(msg)
                .langue(langue)
                .build();
    }

    private Double toDouble(Object o) {
        return o instanceof Number ? ((Number) o).doubleValue() : null;
    }

    private Integer toInt(Object o) {
        return o instanceof Number ? ((Number) o).intValue() : null;
    }
}
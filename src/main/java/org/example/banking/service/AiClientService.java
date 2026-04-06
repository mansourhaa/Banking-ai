package org.example.banking.service;

import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.response.DashboardResponse;
import org.example.banking.repository.UserRepository;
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

    private final RestTemplate restTemplate;
    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    public AiClientService(DashboardService dashboardService,
                           UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(120_000);
        this.restTemplate = new RestTemplate(factory);
    }

    public String getAiResponse(String userMessage,
                                String langue,
                                List<Map<String, String>> history) {
        try {
            // Get current user id from security context
            String email = SecurityContextHolder.getContext()
                    .getAuthentication().getName();
            Long userId = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"))
                    .getId();

            DashboardResponse dashboard = dashboardService.getDashboard(userId);

            Map<String, Object> request = new HashMap<>();
            request.put("userMessage", userMessage);
            request.put("langue", langue);
            request.put("totalBalance", dashboard.getTotalBalance());
            request.put("income30d", dashboard.getIncome());
            request.put("expenses30d", dashboard.getExpenses());
            request.put("savingsRate", dashboard.getSavingsRate());
            request.put("topSpendingCategory", dashboard.getTopCategory());
            request.put("history", history);

            log.info("Sending to AI service: {}", userMessage);

            Map response = restTemplate.postForObject(
                    aiServiceUrl + "/ai/chat",
                    request,
                    Map.class
            );

            if (response != null && response.get("message") != null) {
                log.info("AI response received successfully");
                return (String) response.get("message");
            }

            return getFallbackMessage(langue);

        } catch (Exception e) {
            log.error("AI Service error: {}", e.getMessage());
            return getFallbackMessage(langue);
        }
    }

    private String getFallbackMessage(String langue) {
        return switch (langue) {
            case "AR" -> "عذراً، الخدمة غير متاحة حالياً. يرجى المحاولة مجدداً.";
            case "EN" -> "Sorry, AI service is temporarily unavailable. Please try again.";
            default   -> "Désolé, le service IA est temporairement indisponible. Veuillez réessayer.";
        };
    }
}
package org.example.aiservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aiservice.dto.AiRequest;
import org.example.aiservice.dto.AiResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAdviceService {

    private final ChatClient chatClient;

    public AiResponse getAdvice(AiRequest request) {
        try {
            String response = chatClient.prompt()
                    .user(buildPrompt(request))
                    .call()
                    .content();

            return AiResponse.builder()
                    .response(response)
                    .langue(request.getLangue())
                    .timestamp(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("AiAdviceService error: {}", e.getMessage());
            return AiResponse.builder()
                    .response(fallback(request.getLangue()))
                    .langue(request.getLangue())
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }

    private String buildPrompt(AiRequest request) {

        String langInstruction = switch (request.getLangue()) {
            case "AR" -> "يجب أن تجيب باللغة العربية فقط. كن مفصلاً ومهنياً.";
            case "EN" -> "You must reply in English only. Be detailed and professional.";
            default   -> "Tu dois répondre en français uniquement. Sois détaillé et professionnel.";
        };

        return String.format("""
            LANGUAGE: %s
            
            You are an expert financial advisor at "AI Banking" in Tunisia.
            Generate detailed personalized recommendations based on client profile.
            
            === CLIENT FINANCIAL PROFILE ===
            Balance        : %.2f TND
            Income (30d)   : %.2f TND
            Expenses (30d) : %.2f TND
            Avg Balance    : %.2f TND
            Savings Rate   : %.1f%%
            Transfers today: %d
            Top Spending   : %s
            Net Savings    : %.2f TND
            
            === BANK PRODUCTS ===
            - Savings account : 2.5%% APY
            - DAT 6 months    : 3.8%% guaranteed
            - DAT 12 months   : 4.2%% guaranteed
            - Managed funds   : from 1000 TND
            - Personal loan   : 8%% APR up to 50,000 TND
            - Home loan       : 5.5%% APR up to 500,000 TND
            - Car loan        : 7%% APR up to 80,000 TND
            - Packs           : Basic(free) Silver(9TND) Gold(25TND) Premium(50TND)
            - Cards           : Classic(free) Gold(15TND) Platinum(35TND+cashback 2%%)
            
            === RECOMMENDATION RULES ===
            1. Balance > 20,000 TND:
               → Recommend DAT 12m (4.2%%)
               → Calculate: balance x 4.2%% = X TND/year earned
            2. Balance 5,000-20,000 TND:
               → Recommend savings account (2.5%% APY)
               → Calculate estimated annual interest
            3. Expenses > Income:
               → Urgent budget alert
               → Identify top spending category to reduce
            4. Savings rate < 15%%:
               → Personal savings plan with monthly target
               → 6-month savings goal
            5. Transfers > 3/day:
               → Suggest Premium pack (50 TND/month)
            6. Always:
               → Give exact numbers and calculations
               → Propose 2-3 concrete priority actions
            
            === REQUEST ===
            %s
            
            === RESPONSE FORMAT ===
            - 5-7 detailed sentences
            - Use real client numbers
            - Give 2-3 concrete recommendations with amounts
            - Calculate potential gains or savings
            - End with offer to help more
            """,
                langInstruction,
                safe(request.getTotalBalance()),
                safe(request.getIncome30d()),
                safe(request.getExpenses30d()),
                safe(request.getAvgBalance30d()),
                safe(request.getSavingsRate()),
                request.getTransfersToday(),
                request.getTopSpendingCategory() != null
                        ? request.getTopSpendingCategory() : "N/A",
                safe(request.getIncome30d()) - safe(request.getExpenses30d()),
                request.getUserMessage()
        );
    }

    private double safe(BigDecimal val) {
        return val != null ? val.doubleValue() : 0.0;
    }

    private String fallback(String langue) {
        return switch (langue) {
            case "AR" -> "عذراً، حدث خطأ مؤقت. يرجى المحاولة مجدداً!";
            case "EN" -> "Sorry, a temporary error occurred. Please try again!";
            default   -> "Désolé, une erreur temporaire. Veuillez réessayer!";
        };
    }
}

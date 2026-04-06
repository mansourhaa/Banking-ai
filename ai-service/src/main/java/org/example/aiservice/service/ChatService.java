package org.example.aiservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.aiservice.dto.ChatRequest;
import org.example.aiservice.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;

    public ChatResponse chat(ChatRequest request) {
        try {
            String response = chatClient.prompt()
                    .user(buildPrompt(request))
                    .call()
                    .content();

            return ChatResponse.builder()
                    .message(response)
                    .langue(request.getLangue())
                    .timestamp(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("ChatService error: {}", e.getMessage());
            return ChatResponse.builder()
                    .message(fallback(request.getLangue()))
                    .langue(request.getLangue())
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }

    private String buildPrompt(ChatRequest r) {

        // ── Language instruction ──────────────────────────────────────────
        String langInstruction = switch (r.getLangue() != null ? r.getLangue() : "FR") {
            case "AR" -> """
                يجب أن تجيب باللغة العربية فقط. كن مفصلاً، احترافياً، وودوداً.
                استخدم الأرقام الحقيقية للعميل في ردودك.
                """;
            case "EN" -> """
                You must reply in English only. Be detailed, professional, and friendly.
                Use the client's real numbers in your responses.
                """;
            default -> """
                Tu dois répondre en français uniquement. Sois détaillé, professionnel et chaleureux.
                Utilise les vraies données du client dans ta réponse.
                """;
        };

        // ── Raw numbers ───────────────────────────────────────────────────
        double balance   = safe(r.getTotalBalance());
        double income    = safe(r.getIncome30d());
        double expenses  = safe(r.getExpenses30d());
        double savings = r.getSavingsRate() != null ? r.getSavingsRate().doubleValue() : 0.0;        int    transfers = r.getTransfersToday() != null ? r.getTransfersToday() : 0;
        double net       = income - expenses;
        String top       = r.getTopSpendingCategory() != null ? r.getTopSpendingCategory() : "N/A";

        // ── Derived context ───────────────────────────────────────────────
        double spendRatio  = income > 0 ? (expenses / income) * 100 : 0;
        int    healthScore = computeHealthScore(balance, income, expenses, savings);
        String profile     = deriveProfile(balance, savings, spendRatio);

        // ── Conversation history ──────────────────────────────────────────
        String historyContext = "";
        if (r.getHistory() != null && !r.getHistory().isEmpty()) {
            StringBuilder sb = new StringBuilder("\n=== CONVERSATION HISTORY ===\n");
            r.getHistory().stream()
                    .skip(Math.max(0, r.getHistory().size() - 6))
                    .forEach(msg -> sb.append(msg.getRole())
                            .append(": ")
                            .append(msg.getContent())
                            .append("\n"));
            historyContext = sb.toString();
        }

        return String.format("""
            === LANGUAGE INSTRUCTION ===
            %s

            === YOUR ROLE ===
            You are "AMIR" — an expert AI Banking advisor at "AI Banking" in Tunisia.
            You are warm, precise, and genuinely helpful. You ALWAYS use the client's
            REAL financial numbers. Never give generic advice — every response must
            reference the client's actual balance, income, or spending categories.

            === CLIENT FINANCIAL SNAPSHOT ===
            Balance:            %.2f TND
            Monthly Income:     %.2f TND
            Monthly Expenses:   %.2f TND
            Net Savings:        %.2f TND
            Savings Rate:       %.1f%%
            Spending Ratio:     %.1f%% of income spent
            Top Spending:       %s
            Transfers Today:    %d
            Financial Profile:  %s
            Health Score:       %d / 100

            === CONTEXTUAL ALERTS (use these to guide your response) ===
            %s

            === BANK PRODUCTS & EXACT PRICES ===
            ACCOUNTS:
              - Courant    : daily transactions, debit card, free transfers
              - Epargne    : 2.5%% APY → your balance earns %.2f TND/year
              - Pro        : business banking, invoicing tools

            CARDS:
              - Classic    : free, limit 1000 TND/day
              - Gold       : 15 TND/month, limit 5000 TND/day, travel insurance
              - Platinum   : 35 TND/month, unlimited, cashback 2%%, lounge access

            LOANS:
              - Personal   : up to 50,000 TND, 8%% APR, 1-7 years
              - Home       : up to 500,000 TND, 5.5%% APR, 25 years max
              - Car        : up to 80,000 TND, 7%% APR, 1-7 years
              - Student    : up to 20,000 TND, 4%% APR, 10 years max

            PACKS:
              - Basic      : free - current account + Classic card
              - Silver     : 9 TND/month - Gold card + priority support
              - Gold       : 25 TND/month - Platinum + investments access
              - Premium    : 50 TND/month - unlimited transfers + dedicated advisor

            INVESTMENTS:
              - DAT 6m     : 3.8%% → %.2f TND earned in 6 months
              - DAT 12m    : 4.2%% → %.2f TND earned per year
              - Funds      : managed portfolio from 1000 TND
              - BVMT       : Tunis stock exchange, 0.5%% commission

            TRANSFERS:
              - AI Banking : free and instant
              - National   : 1 TND flat fee
              - SWIFT      : 15 TND + 0.1%% of amount

            DIGITAL:
              - Mobile app iOS/Android, bill payments, QR payment at 5000+ merchants

            CONTACT:
              - 50+ branches | Mon-Fri 8:00-17:00 | Tel: 71 000 000 | support@aibanking.tn

            %s

            === CLIENT QUESTION ===
            %s

            === RESPONSE RULES ===
            1. ALWAYS reference at least 2 real numbers from the client's data
            2. If balance > 20000 TND → recommend DAT + show exact earnings calculation
            3. If expenses > income → start with urgent budget warning using real amounts
            4. If savings rate < 10%% → suggest savings account with projected yearly gain
            5. If transfers >= 3 today → mention Premium pack with cost-benefit
            6. If health score < 40 → be empathetic, offer 3 concrete immediate actions
            7. If health score > 70 → congratulate + suggest next wealth-building step
            8. Length: 4-6 sentences. End with ONE specific follow-up question.
            9. NEVER say "I don't have access to your data" — you have all the data above.
            10. Be personal: use real amounts like "votre solde de X TND" / "your balance of X TND".
            """,
                // Language
                langInstruction,
                // Financial snapshot (10 values)
                balance, income, expenses, net, savings, spendRatio, top, transfers, profile, healthScore,
                // Alerts
                buildAlerts(balance, income, expenses, savings, transfers),
                // Product calculations with real numbers
                balance * 0.025,        // Epargne yearly interest
                balance * 0.019,        // DAT 6m earnings  (3.8% / 2)
                balance * 0.042,        // DAT 12m earnings
                // History + question
                historyContext,
                r.getUserMessage()
        );
    }

    // ── Helper: financial health score 0-100 ─────────────────────────────────
    private int computeHealthScore(double balance, double income,
                                   double expenses, double savings) {
        int score = 50;

        if      (balance > 20000) score += 20;
        else if (balance > 10000) score += 12;
        else if (balance > 5000)  score += 6;
        else if (balance < 500)   score -= 15;

        if      (savings > 30) score += 20;
        else if (savings > 20) score += 12;
        else if (savings > 10) score += 6;
        else if (savings < 0)  score -= 20;

        if (income > 0) {
            double ratio = expenses / income;
            if      (ratio < 0.5) score += 10;
            else if (ratio < 0.7) score += 5;
            else if (ratio > 1.0) score -= 15;
        }
        return Math.max(0, Math.min(100, score));
    }

    // ── Helper: human-readable profile label ─────────────────────────────────
    private String deriveProfile(double balance, double savings, double spendRatio) {
        if (savings > 30 && balance > 15000) return "Wealth Builder";
        if (savings > 20)                    return "Disciplined Saver";
        if (savings > 10)                    return "Balanced Manager";
        if (spendRatio > 90)                 return "High Spender - needs attention";
        if (balance < 1000)                  return "Needs Attention";
        return "Developing Saver";
    }

    // ── Helper: contextual alerts injected into prompt ────────────────────────
    private String buildAlerts(double balance, double income, double expenses,
                               double savings, int transfers) {
        StringBuilder alerts = new StringBuilder();
        boolean hasAlert = false;

        if (expenses > income && income > 0) {
            alerts.append("OVERSPENDING: Expenses (")
                    .append(String.format("%.0f", expenses))
                    .append(" TND) exceed income (")
                    .append(String.format("%.0f", income)).append(" TND)\n");
            hasAlert = true;
        }
        if (savings < 10 && income > 0) {
            alerts.append("LOW SAVINGS RATE: ")
                    .append(String.format("%.1f", savings))
                    .append("% — recommend savings account at 2.5% APY\n");
            hasAlert = true;
        }
        if (balance > 20000) {
            alerts.append("HIGH BALANCE OPPORTUNITY: ")
                    .append(String.format("%.0f", balance))
                    .append(" TND — DAT 12m earns ")
                    .append(String.format("%.0f", balance * 0.042))
                    .append(" TND/year\n");
            hasAlert = true;
        }
        if (transfers >= 3) {
            alerts.append("FREQUENT TRANSFERS: ").append(transfers)
                    .append(" today — Premium Pack (50 TND/mo) = unlimited transfers\n");
            hasAlert = true;
        }
        if (!hasAlert) {
            alerts.append("No critical alerts — client is in stable financial position\n");
        }
        return alerts.toString();
    }

    private double safe(BigDecimal val) {
        return val != null ? val.doubleValue() : 0.0;
    }

    private String fallback(String langue) {
        return switch (langue != null ? langue : "FR") {
            case "AR" -> "عذراً، حدث خطأ مؤقت. يرجى المحاولة مجدداً!";
            case "EN" -> "Sorry, a temporary error occurred. Please try again!";
            default   -> "Désolé, une erreur temporaire. Veuillez réessayer!";
        };
    }
}
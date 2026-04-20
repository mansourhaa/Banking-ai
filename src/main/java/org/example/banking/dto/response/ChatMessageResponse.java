package org.example.banking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessageResponse {
    private String        role;
    private String        content;
    private String        langue;
    private LocalDateTime date;

    // ── AI metadata ─────────────────────────────────────────
    private String  intent;          // CHECK_BALANCE | LOAN_REQUEST | etc.
    private String  sentiment;       // NEUTRAL | URGENT | NEGATIVE | etc.
    private Integer healthScore;     // 0-100
    private String  financialProfile;// Wealth Builder | High Spender | etc.
    private Boolean isCredit;        // true when a loan was detected

    // ── Loan simulation card (non-null only when isCredit=true) ────
    private LoanResult loanParams;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanResult {
        private Double  amount;
        private Integer durationYears;
        private Double  annualRate;
        private Double  monthlyPayment;
        private Double  totalCost;
        private Double  totalInterest;
        private String  loanType;
    }
}
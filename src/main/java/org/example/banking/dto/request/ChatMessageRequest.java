package org.example.banking.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageRequest {

    @NotBlank(message = "Message is required")
    private String message;

    private String langue = "FR";

    // ── Loan simulation params (optional) ──────────────────
    // Set by the frontend when the user clicks "Ask AMIR about this loan"
    private Boolean isLoanSimulation = false;
    private Double  loanAmount;        // ex: 20000.0
    private Integer loanYears;         // ex: 5
    private Double  loanAnnualRate;    // ex: 8.0 (percent)
    private String  loanType;          // "Personal" | "Mortgage" | "Auto" | "Student"
}
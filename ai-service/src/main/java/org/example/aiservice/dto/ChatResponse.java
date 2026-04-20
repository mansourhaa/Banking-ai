package org.example.aiservice.dto;

import lombok.*;
import org.example.aiservice.service.ChatService.LoanResult;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ChatResponse {
    private String        message;
    private String        langue;
    private LocalDateTime timestamp;
    private boolean       isCredit;
    private LoanResult    loanParams;
    private int           healthScore;
    private String        questionType;     //
    private String        intent;           //
    private String        sentiment;        //
    private String        financialProfile; //
}
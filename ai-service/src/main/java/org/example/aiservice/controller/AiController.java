package org.example.aiservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.aiservice.dto.AiRequest;
import org.example.aiservice.dto.AiResponse;
import org.example.aiservice.dto.ChatRequest;
import org.example.aiservice.dto.ChatResponse;
import org.example.aiservice.service.AiAdviceService;
import org.example.aiservice.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiAdviceService aiAdviceService;
    private final ChatService chatService;

    @PostMapping("/advice")
    public ResponseEntity<AiResponse> getAdvice(
            @RequestBody AiRequest request) {
        return ResponseEntity.ok(
                aiAdviceService.getAdvice(request));
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request) {
        return ResponseEntity.ok(
                chatService.chat(request));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AI Service running!");
    }
}
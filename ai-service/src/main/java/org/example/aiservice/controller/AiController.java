package org.example.aiservice.controller;

import lombok.RequiredArgsConstructor;
import org.example.aiservice.dto.ChatRequest;
import org.example.aiservice.dto.ChatResponse;
import org.example.aiservice.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiController {

    private final ChatService chatService;

    // ── Normal response (JSON) ────────────────────────
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatService.chat(request));
    }

    // ── Streaming response (SSE) ──────────────────────
    @PostMapping(
            value = "/chat/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> stream(
            @RequestBody ChatRequest request) {
        return chatService.stream(request);
    }

    // ── Health check ──────────────────────────────────
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok(
                "AMIR is running! 🚀");
    }
}
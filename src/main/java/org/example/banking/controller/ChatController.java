package org.example.banking.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.banking.dto.request.ChatMessageRequest;
import org.example.banking.dto.response.ApiResponse;
import org.example.banking.dto.response.ChatMessageResponse;
import org.example.banking.service.ChatHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatHistoryService chatHistoryService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChatMessageResponse>> sendMessage(
            @Valid @RequestBody ChatMessageRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        chatHistoryService.sendMessage(request),
                        "Message sent!"));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getHistory() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        chatHistoryService.getHistory()));
    }

    @DeleteMapping("/history")
    public ResponseEntity<ApiResponse<Void>> clearHistory() {
        chatHistoryService.clearHistory();
        return ResponseEntity.ok(
                ApiResponse.success(null, "History cleared!"));
    }
}
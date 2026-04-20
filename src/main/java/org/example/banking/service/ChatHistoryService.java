package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import org.example.banking.dto.request.ChatMessageRequest;
import org.example.banking.dto.response.ChatMessageResponse;
import org.example.banking.model.ChatMessage;
import org.example.banking.dao.repository.ChatMessageRepository;
import org.example.banking.dao.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatHistoryService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository        userRepository;
    private final AiClientService       aiClientService;

    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        Long userId = getCurrentUserId();

        // 1. Save user message
        chatMessageRepository.save(ChatMessage.builder()
                .userId(userId)
                .role("user")
                .content(request.getMessage())
                .build());

        // 2. Build conversation history (last 20 msgs for context)
        List<Map<String, String>> history = chatMessageRepository
                .findTop20ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(m -> {
                    Map<String, String> msg = new HashMap<>();
                    msg.put("role",    m.getRole());
                    msg.put("content", m.getContent());
                    return msg;
                })
                .collect(Collectors.toList());

        // 3. Call AI service — get FULL enriched response
        ChatMessageResponse aiResponse = aiClientService.getAiResponse(request, history);

        // 4. Save AI response in DB
        chatMessageRepository.save(ChatMessage.builder()
                .userId(userId)
                .role("assistant")
                .content(aiResponse.getContent())
                .build());

        // 5. Return enriched response (with intent, sentiment, loanParams…)
        return aiResponse;
    }

    public List<ChatMessageResponse> getHistory() {
        Long userId = getCurrentUserId();
        return chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId)
                .stream()
                .map(m -> ChatMessageResponse.builder()
                        .role(m.getRole())
                        .content(m.getContent())
                        .build())
                .collect(Collectors.toList());
    }

    public void clearHistory() {
        Long userId = getCurrentUserId();
        chatMessageRepository.deleteAll(
                chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId));
    }
}
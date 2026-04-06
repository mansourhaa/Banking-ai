package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import org.example.banking.dto.request.ChatMessageRequest;
import org.example.banking.dto.response.ChatMessageResponse;
import org.example.banking.model.ChatMessage;
import org.example.banking.repository.ChatMessageRepository;
import org.example.banking.repository.UserRepository;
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
    private final UserRepository userRepository;
    private final AiClientService aiClientService;

    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    public ChatMessageResponse sendMessage(ChatMessageRequest request) {
        Long userId = getCurrentUserId();

        // Save user message
        chatMessageRepository.save(ChatMessage.builder()
                .userId(userId)
                .role("user")
                .content(request.getMessage())
                .build());

        // Get last 20 messages as context
        List<Map<String, String>> history = chatMessageRepository
                .findTop20ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(m -> {
                    Map<String, String> msg = new HashMap<>();
                    msg.put("role", m.getRole());
                    msg.put("content", m.getContent());
                    return msg;
                })
                .collect(Collectors.toList());

        // Call AI service
        String aiResponse = aiClientService.getAiResponse(
                request.getMessage(),
                request.getLangue(),
                history
        );

        // Save AI response
        chatMessageRepository.save(ChatMessage.builder()
                .userId(userId)
                .role("assistant")
                .content(aiResponse)
                .build());

        return ChatMessageResponse.builder()
                .role("assistant")
                .content(aiResponse)
                .build();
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

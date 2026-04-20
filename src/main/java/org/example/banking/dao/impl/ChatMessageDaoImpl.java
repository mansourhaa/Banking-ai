package org.example.banking.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.ChatMessageDAO;
import org.example.banking.model.ChatMessage;
import org.example.banking.dao.repository.ChatMessageRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChatMessageDaoImpl implements ChatMessageDAO {

    private final ChatMessageRepository chatMessageRepository;

    @Override
    public ChatMessage save(ChatMessage message) {
        return chatMessageRepository.save(message);
    }

    @Override
    public List<ChatMessage> findByUserIdOrderByCreatedAtAsc(Long userId) {
        return chatMessageRepository
                .findByUserIdOrderByCreatedAtAsc(userId);
    }

    @Override
    public List<ChatMessage> findTop20ByUserIdOrderByCreatedAtDesc(
            Long userId) {
        return chatMessageRepository
                .findTop20ByUserIdOrderByCreatedAtDesc(userId);
    }
}
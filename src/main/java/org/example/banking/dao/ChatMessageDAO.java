package org.example.banking.dao;

import org.example.banking.model.ChatMessage;
import java.util.List;

public interface ChatMessageDAO {
    ChatMessage       save(ChatMessage message);
    List<ChatMessage> findByUserIdOrderByCreatedAtAsc(Long userId);
    List<ChatMessage> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
}
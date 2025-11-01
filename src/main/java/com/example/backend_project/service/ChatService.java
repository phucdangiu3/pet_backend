package com.example.backend_project.service;

import com.example.backend_project.entity.ChatMessage;
import com.example.backend_project.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    public ChatMessage saveMessage(ChatMessage message) {
        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getMessagesBetween(String user1, String user2) {
        return chatMessageRepository
                .findByFromUserAndToUserOrFromUserAndToUserOrderByTimestampAsc(
                        user1, user2, user2, user1
                );
    }

    public List<ChatMessage> getAllChatUsers(String toUser) {
        return chatMessageRepository.findDistinctByToUser(toUser);
    }
}

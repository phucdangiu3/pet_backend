package com.example.backend_project.controller;

import com.example.backend_project.entity.ChatMessage;
import com.example.backend_project.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    // Gửi tin nhắn qua REST (nếu không dùng WebSocket)
    @PostMapping("/message")
    public ChatMessage sendMessage(@RequestBody ChatMessage message) {
        return chatService.saveMessage(message);
    }

    // Lấy hội thoại giữa 2 người
    @GetMapping("/conversations/{id}")
    public List<ChatMessage> getUserConversations(@PathVariable String id, @RequestParam String from) {
        return chatService.getMessagesBetween(from, id);
    }

    // Admin: lấy tất cả user đã nhắn
    @GetMapping("/users")
    public List<ChatMessage> getAllChatUsers() {
        return chatService.getAllChatUsers("admin");
    }
}

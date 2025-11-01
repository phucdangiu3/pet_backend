package com.example.backend_project.websocket;

import com.example.backend_project.entity.ChatMessage;
import com.example.backend_project.service.ChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final ChatService chatService;
    private final ObjectMapper mapper = new ObjectMapper();

    // Lưu map userId → WebSocketSession
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(ChatService chatService) {
        this.chatService = chatService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("✅ New WebSocket connected: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        MessagePayload payload = mapper.readValue(message.getPayload(), MessagePayload.class);

        if ("join".equals(payload.getType())) {
            sessions.put(payload.getUserId(), session);
            System.out.println("👤 " + payload.getUserId() + " joined chat");
            return;
        }

        if ("message".equals(payload.getType())) {
            // Save message
            ChatMessage chat = new ChatMessage();
            chat.setFromUser(payload.getFrom());
            chat.setToUser(payload.getTo());
            chat.setText(payload.getText());
            chatService.saveMessage(chat);

            // Send to receiver if online
            WebSocketSession receiver = sessions.get(payload.getTo());
            if (receiver != null && receiver.isOpen()) {
                receiver.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.values().removeIf(s -> s.getId().equals(session.getId()));
        System.out.println("❌ Disconnected: " + session.getId());
    }
}

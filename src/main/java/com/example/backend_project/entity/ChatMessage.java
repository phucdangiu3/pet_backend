package com.example.backend_project.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;

@Entity
@Table(name = "chat_messages")
@Getter
@Setter
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fromUser;   // Người gửi

    @Column(nullable = false)
    private String toUser;     // Người nhận

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;       // Nội dung tin nhắn

    @CreationTimestamp
    private Instant timestamp;
}

package com.example.backend_project.websocket;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MessagePayload {
    private String type; // "join" hoặc "message"
    private String userId;
    private String from;
    private String to;
    private String text;
}

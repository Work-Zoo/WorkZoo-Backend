package com.cdac.freelancer.dto.chat;

import lombok.Data;

@Data
public class ChatMessage {
    private String senderId;
    private String recipientId;
    private String projectId;
    private String content;
    private String timestamp; // ISO string from frontend
}

package com.cdac.freelancer.dto.notification;

import java.time.Instant;

public class NotificationResponse {
    private String id;
    private String message;
    private String senderName;
    private Instant createdAt;
    private boolean read;

    public NotificationResponse(String id, String message, String senderName, Instant createdAt, boolean read) {
        this.id = id;
        this.message = message;
        this.senderName = senderName;
        this.createdAt = createdAt;
        this.read = read;

    }

    // getters
}

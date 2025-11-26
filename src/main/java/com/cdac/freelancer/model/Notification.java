package com.cdac.freelancer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "notifications")
@CompoundIndex(name = "idx_notif_recipient", def = "{'recipientId': 1, 'read': 1}")
public class Notification {

    public enum Type {
        SYSTEM,
        PROJECT,
        BID,
        PAYMENT,
        MESSAGE
    }

    @Id
    private String id;

    private String recipientId;

    private Type type;

    private String title;

    private String body;

    private Boolean read = false;

    private Instant createdAt = Instant.now();

    public Notification() {
    }

    public String getId() {
        return id;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Boolean getRead() {
        return read;
    }

    public void setRead(Boolean read) {
        this.read = read;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

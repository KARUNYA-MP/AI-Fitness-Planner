package com.fitplanner.dto;

import java.time.LocalDateTime;

public class ChatResponse {
    private String sender;
    private String message;
    private LocalDateTime createdAt;

    public ChatResponse() {}

    public ChatResponse(String sender, String message, LocalDateTime createdAt) {
        this.sender = sender;
        this.message = message;
        this.createdAt = createdAt;
    }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

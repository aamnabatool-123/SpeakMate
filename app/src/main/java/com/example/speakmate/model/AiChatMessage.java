package com.example.speakmate.model;

/**
 * Model representing a chat message exchanged between the user and the AI Tutor.
 */
public class AiChatMessage {
    private String id;
    private String message;
    private boolean isUser;
    private long timestamp;

    public AiChatMessage() {
    }

    public AiChatMessage(String id, String message, boolean isUser, long timestamp) {
        this.id = id;
        this.message = message;
        this.isUser = isUser;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUser() {
        return isUser;
    }

    public long getTimestamp() {
        return timestamp;
    }
}

// Updated for SpeakMate modular release

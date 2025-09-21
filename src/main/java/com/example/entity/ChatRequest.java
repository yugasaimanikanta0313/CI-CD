package com.example.entity;


import java.util.List;

public class ChatRequest {
    private List<ChatMessage> messages;

    // Default constructor for Jackson
    public ChatRequest() {
    }

    public ChatRequest(List<ChatMessage> messages) {
        this.messages = messages;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }
}


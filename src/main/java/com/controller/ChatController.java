package com.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.example.entity.ChatMessage;
import com.example.entity.ChatRequest;
import com.example.entity.ChatResponse;
import com.example.service.ChatService;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ChatResponse processChat(@RequestBody ChatRequest request) {
        List<ChatMessage> messages = request.getMessages();
        String response = chatService.generateChatResponse(messages);
        return new ChatResponse(response);
    }
}



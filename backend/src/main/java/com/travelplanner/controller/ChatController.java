package com.travelplanner.controller;

import com.travelplanner.dto.ChatRequest;
import com.travelplanner.dto.ChatResponse;
import com.travelplanner.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request,
            Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(401).build();
        }

        ChatResponse response = chatService.processChat(request, authentication.getName());
        return ResponseEntity.ok(response);
    }
}

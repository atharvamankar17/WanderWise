package com.travelplanner.service;

import com.travelplanner.dto.ChatRequest;
import com.travelplanner.dto.ChatResponse;

public interface ChatService {
    ChatResponse processChat(ChatRequest request, String userEmail);
}

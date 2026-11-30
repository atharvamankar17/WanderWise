package com.travelplanner.service;

import com.travelplanner.dto.RecommendationRequest;
import com.travelplanner.dto.RecommendationResponse;

import java.util.List;

public interface RecommendationService {
    void addRecommendation(RecommendationRequest request, String userEmail);
    List<RecommendationResponse> getRecommendationsByDestination(String destination);
    List<RecommendationResponse> getAllRecommendations();
}

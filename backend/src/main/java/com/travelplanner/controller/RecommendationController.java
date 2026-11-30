package com.travelplanner.controller;

import com.travelplanner.dto.RecommendationRequest;
import com.travelplanner.dto.RecommendationResponse;
import com.travelplanner.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    public ResponseEntity<?> addRecommendation(@RequestBody RecommendationRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName(); // Extracted from JWT
            
            recommendationService.addRecommendation(request, email);
            return ResponseEntity.ok(Map.of("message", "Recommendation added successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{destination}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendationsByDestination(@PathVariable String destination) {
        List<RecommendationResponse> responses = recommendationService.getRecommendationsByDestination(destination);
        return ResponseEntity.ok(responses);
    }

    @GetMapping
    public ResponseEntity<List<RecommendationResponse>> getAllRecommendations() {
        List<RecommendationResponse> responses = recommendationService.getAllRecommendations();
        return ResponseEntity.ok(responses);
    }
}

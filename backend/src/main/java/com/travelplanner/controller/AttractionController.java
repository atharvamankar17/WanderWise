package com.travelplanner.controller;

import com.travelplanner.dto.AttractionDTO;
import com.travelplanner.service.AIService;
import com.travelplanner.service.AttractionSelectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/attractions")
public class AttractionController {

    private final AIService aiService;
    private final AttractionSelectionService attractionSelectionService;

    public AttractionController(AIService aiService, AttractionSelectionService attractionSelectionService) {
        this.aiService = aiService;
        this.attractionSelectionService = attractionSelectionService;
    }

    @GetMapping
    public ResponseEntity<?> getAttractions(
            @RequestParam String destination,
            @RequestParam int days,
            @RequestParam double budget) {
        try {
            List<AttractionDTO> attractions = aiService.fetchAttractions(destination, days, budget);
            return ResponseEntity.ok(attractions);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error fetching attractions: " + e.getMessage());
        }
    }

    @org.springframework.web.bind.annotation.PostMapping("/select")
    public ResponseEntity<?> selectAttractions(@org.springframework.web.bind.annotation.RequestBody com.travelplanner.dto.SelectedAttractionsRequest request) {
        try {
            return ResponseEntity.ok(attractionSelectionService.processSelectedAttractions(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}

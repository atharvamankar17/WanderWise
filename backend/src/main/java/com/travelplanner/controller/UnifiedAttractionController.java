package com.travelplanner.controller;

import com.travelplanner.dto.AttractionResponse;
import com.travelplanner.service.AttractionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/all-attractions")
public class UnifiedAttractionController {

    private final AttractionService attractionService;

    public UnifiedAttractionController(AttractionService attractionService) {
        this.attractionService = attractionService;
    }

    @GetMapping
    public ResponseEntity<List<AttractionResponse>> getAllAttractions(
            @RequestParam String destination,
            @RequestParam int days,
            @RequestParam double budget) {
        
        List<AttractionResponse> responses = attractionService.getAllAttractions(destination, days, budget);
        return ResponseEntity.ok(responses);
    }
}

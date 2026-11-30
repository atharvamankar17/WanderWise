package com.travelplanner.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Root endpoint — provides a welcome message and lists available API routes.
 */
@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        return Map.of(
                "application", "AI-Powered Travel Planner",
                "status", "Running",
                "endpoints", Map.of(
                        "auth", "/api/auth/register, /api/auth/login",
                        "attractions", "/api/attractions?destination=Goa&days=3&budget=50000",
                        "hotels", "/api/hotels?lat=15.5&lng=73.8",
                        "travel", "/api/travel/options?source=Pune&destination=Delhi",
                        "travelSelect", "POST /api/travel/select",
                        "recommendations", "/api/recommendations?destination=Goa",
                        "trips", "/api/trips (requires JWT)",
                        "test", "/api/test"
                )
        );
    }
}

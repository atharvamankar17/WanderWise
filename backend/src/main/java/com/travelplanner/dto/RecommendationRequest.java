package com.travelplanner.dto;

import lombok.Data;

@Data
public class RecommendationRequest {
    private String destination;
    private String attractionName;
    private String description;
    private double latitude;
    private double longitude;
}

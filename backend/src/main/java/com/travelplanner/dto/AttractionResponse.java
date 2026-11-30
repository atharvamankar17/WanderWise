package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttractionResponse {
    private String name;
    private String description;
    private double latitude;
    private double longitude;
    private String source;
    private double score;
    private String imageUrl;

    public AttractionResponse(String name, String description, double latitude, double longitude, String source, double score) {
        this.name = name;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.source = source;
        this.score = score;
    }
}

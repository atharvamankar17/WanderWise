package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectedAttractionDTO {
    private String name;
    private double latitude;
    private double longitude;
    private String description;
    private String source;
    private String imageUrl;

    public SelectedAttractionDTO(String name, double latitude, double longitude, String description, String source) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.source = source;
    }
}

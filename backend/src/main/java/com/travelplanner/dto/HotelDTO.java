package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelDTO {
    private String name;
    private double latitude;
    private double longitude;
    private Double distance;
    private Double price;
    private Double score;

    public HotelDTO(String name, double latitude, double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    public HotelDTO(String name, double latitude, double longitude, Double price) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.price = price;
    }
}

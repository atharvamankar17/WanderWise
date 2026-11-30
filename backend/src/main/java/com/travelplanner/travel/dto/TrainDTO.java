package com.travelplanner.travel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing a train option.
 * Contains train name, timings, duration, price, and route.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TrainDTO {
    private String trainName;
    private String departureTime;
    private String arrivalTime;
    private double duration;    // in hours
    private double price;
    private String source;
    private String destination;
    private double score;       // ranking score (lower is better)
}

package com.travelplanner.travel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object representing a flight option.
 * Contains airline info, timings, duration, price, and route.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlightDTO {
    private String airline;
    private String departureTime;
    private String arrivalTime;
    private double duration;    // in hours
    private double price;
    private String source;
    private String destination;
    private double score;       // ranking score (lower is better)
}

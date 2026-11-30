package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectedFlightDTO {
    private String airline;
    private String departureTime;
    private String arrivalTime;
    private String source;
    private String destination;
    private double price;
}

package com.travelplanner.travel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Aggregated response containing ranked flight and train options.
 * Returned by the travel options endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelResponse {
    private List<FlightDTO> flights;
    private List<TrainDTO> trains;
}

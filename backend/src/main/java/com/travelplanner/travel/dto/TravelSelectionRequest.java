package com.travelplanner.travel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for selecting a travel option.
 * The 'type' field indicates FLIGHT or TRAIN.
 * The 'selectedOption' holds the chosen option's details as a generic object
 * (deserialized to FlightDTO or TrainDTO based on type).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelSelectionRequest {
    private String type;            // "FLIGHT" or "TRAIN"
    private Object selectedOption;  // the chosen flight or train object
    private String source;
    private String destination;
}

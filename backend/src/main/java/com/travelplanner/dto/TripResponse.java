package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TripResponse {
    private Long id;
    private String destination;
    private int days;
    private double budget;
    private HotelDTO hotel;
    private SelectedFlightDTO selectedFlight;
    private SelectedTrainDTO selectedTrain;
    private List<SelectedAttractionDTO> attractions;
    private List<ItineraryDayDTO> itinerary;
}

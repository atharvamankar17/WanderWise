package com.travelplanner.service;

import com.travelplanner.dto.FlightDTO;
import com.travelplanner.dto.SelectedFlightDTO;
import java.util.List;

public interface FlightService {
    List<FlightDTO> getFlights(String source, String destination);
    SelectedFlightDTO processSelectedFlight(SelectedFlightDTO flight);
}


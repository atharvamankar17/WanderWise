package com.travelplanner.service;

import com.travelplanner.dto.SaveTripRequest;
import com.travelplanner.dto.TripResponse;

import java.util.List;

public interface TripService {
    TripResponse saveTrip(SaveTripRequest request, String username);
    List<TripResponse> getUserTrips(String username);
}

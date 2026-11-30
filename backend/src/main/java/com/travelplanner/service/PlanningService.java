package com.travelplanner.service;

import com.travelplanner.dto.ItineraryResponse;
import com.travelplanner.dto.PlanRequest;

public interface PlanningService {
    ItineraryResponse generateItinerary(PlanRequest request);
}

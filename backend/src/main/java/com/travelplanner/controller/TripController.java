package com.travelplanner.controller;

import com.travelplanner.dto.SaveTripRequest;
import com.travelplanner.dto.TripResponse;
import com.travelplanner.service.TripService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @PostMapping
    public ResponseEntity<TripResponse> saveTrip(
            @RequestBody SaveTripRequest request,
            Authentication authentication) {
        // authentication.getName() returns the email since we use email as the username in UserDetails
        TripResponse response = tripService.saveTrip(request, authentication.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TripResponse>> getUserTrips(Authentication authentication) {
        List<TripResponse> responses = tripService.getUserTrips(authentication.getName());
        return ResponseEntity.ok(responses);
    }
}

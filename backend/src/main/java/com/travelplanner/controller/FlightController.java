package com.travelplanner.controller;

import com.travelplanner.dto.FlightDTO;
import com.travelplanner.dto.SelectedFlightDTO;
import com.travelplanner.service.FlightService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public ResponseEntity<List<FlightDTO>> getFlights(
            @RequestParam String source,
            @RequestParam String destination) {
        
        List<FlightDTO> flights = flightService.getFlights(source, destination);
        return ResponseEntity.ok(flights);
    }

    @PostMapping("/select")
    public ResponseEntity<SelectedFlightDTO> selectFlight(@RequestBody SelectedFlightDTO flight) {
        try {
            SelectedFlightDTO processedFlight = flightService.processSelectedFlight(flight);
            return ResponseEntity.ok(processedFlight);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

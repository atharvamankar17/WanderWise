package com.travelplanner.travel.controller;

import com.travelplanner.travel.dto.TravelResponse;
import com.travelplanner.travel.dto.TravelSelectionRequest;
import com.travelplanner.travel.service.TravelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for the Travel Engine.
 * Provides endpoints for fetching ranked travel options and selecting a travel option.
 */
@RestController
@RequestMapping("/api/travel")
public class TravelController {

    private final TravelService travelService;

    public TravelController(TravelService travelService) {
        this.travelService = travelService;
    }

    /**
     * GET /api/travel/options?source=Pune&destination=Delhi
     *
     * Returns ranked flight and train options for the given route.
     *
     * @param source      departure city
     * @param destination arrival city
     * @return TravelResponse with sorted flights and trains
     */
    @GetMapping("/options")
    public ResponseEntity<TravelResponse> getTravelOptions(
            @RequestParam String source,
            @RequestParam String destination) {

        TravelResponse response = travelService.getTravelOptions(source, destination);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /api/travel/select
     *
     * Accepts a travel selection (flight or train) and validates it.
     * Returns the confirmed selection.
     *
     * @param request body containing type, selectedOption, source, destination
     * @return validated selection response
     */
    @PostMapping("/select")
    public ResponseEntity<?> selectTravelOption(@RequestBody TravelSelectionRequest request) {
        try {
            Map<String, Object> result = travelService.selectTravelOption(request);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

package com.travelplanner.travel.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.travel.dto.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Orchestrator service for the Travel Engine.
 * Coordinates data fetching, ranking, and selection validation.
 */
@Service
public class TravelService {

    private final TravelDataService travelDataService;
    private final TravelRankingService travelRankingService;
    private final ObjectMapper objectMapper;

    public TravelService(TravelDataService travelDataService,
                         TravelRankingService travelRankingService,
                         ObjectMapper objectMapper) {
        this.travelDataService = travelDataService;
        this.travelRankingService = travelRankingService;
        this.objectMapper = objectMapper;
    }

    /**
     * Fetches and ranks travel options for a given route.
     *
     * Flow:
     * 1. Generate mock flights via TravelDataService
     * 2. Generate mock trains via TravelDataService
     * 3. Rank both lists using heap-based TravelRankingService
     * 4. Return aggregated TravelResponse
     *
     * @param source      departure city
     * @param destination arrival city
     * @return TravelResponse with ranked flights and trains
     */
    public TravelResponse getTravelOptions(String source, String destination) {
        // 1. Fetch mock data
        List<FlightDTO> flights = travelDataService.generateFlights(source, destination);
        List<TrainDTO> trains = travelDataService.generateTrains(source, destination);

        // 2. Rank using heap
        List<FlightDTO> rankedFlights = travelRankingService.rankFlights(flights);
        List<TrainDTO> rankedTrains = travelRankingService.rankTrains(trains);

        // 3. Assemble response
        return new TravelResponse(rankedFlights, rankedTrains);
    }

    /**
     * Validates and processes a travel option selection.
     * Converts the generic selectedOption object into the appropriate DTO
     * based on the type field.
     *
     * @param request the selection request containing type and chosen option
     * @return a Map representing the validated selection with metadata
     * @throws IllegalArgumentException if type is invalid
     */
    public Map<String, Object> selectTravelOption(TravelSelectionRequest request) {
        String type = request.getType();

        if (type == null || (!type.equalsIgnoreCase("FLIGHT") && !type.equalsIgnoreCase("TRAIN"))) {
            throw new IllegalArgumentException("Invalid travel type. Must be FLIGHT or TRAIN.");
        }

        Object selectedOption = request.getSelectedOption();
        if (selectedOption == null) {
            throw new IllegalArgumentException("Selected option cannot be null.");
        }

        // Convert the generic object to the correct DTO for validation
        if (type.equalsIgnoreCase("FLIGHT")) {
            FlightDTO flight = objectMapper.convertValue(selectedOption, FlightDTO.class);
            return Map.of(
                    "status", "SELECTED",
                    "type", "FLIGHT",
                    "source", request.getSource(),
                    "destination", request.getDestination(),
                    "selectedOption", flight
            );
        } else {
            TrainDTO train = objectMapper.convertValue(selectedOption, TrainDTO.class);
            return Map.of(
                    "status", "SELECTED",
                    "type", "TRAIN",
                    "source", request.getSource(),
                    "destination", request.getDestination(),
                    "selectedOption", train
            );
        }
    }
}

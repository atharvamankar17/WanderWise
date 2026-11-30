package com.travelplanner.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.dto.HotelDTO;
import com.travelplanner.dto.ItineraryDayDTO;
import com.travelplanner.dto.ItineraryResponse;
import com.travelplanner.dto.SaveTripRequest;
import com.travelplanner.dto.SelectedAttractionDTO;
import com.travelplanner.dto.SelectedFlightDTO;
import com.travelplanner.dto.SelectedTrainDTO;
import com.travelplanner.dto.TripResponse;
import com.travelplanner.model.Trip;
import com.travelplanner.model.User;
import com.travelplanner.repository.TripRepository;
import com.travelplanner.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final PlanningService planningService;

    public TripServiceImpl(TripRepository tripRepository, UserRepository userRepository, ObjectMapper objectMapper, PlanningService planningService) {
        this.tripRepository = tripRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.planningService = planningService;
    }

    @Override
    public TripResponse saveTrip(SaveTripRequest request, String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            Trip trip = new Trip();
            trip.setDestination(request.getDestination());
            trip.setDays(request.getDays());
            trip.setBudget(request.getBudget());
            trip.setUser(user);

            List<ItineraryDayDTO> itinerary = request.getItinerary();
            if ((itinerary == null || itinerary.isEmpty() || (itinerary.size() == 1 && request.getDays() > 1))
                    && request.getAttractions() != null && !request.getAttractions().isEmpty()) {
                try {
                    com.travelplanner.dto.PlanRequest planRequest = new com.travelplanner.dto.PlanRequest(
                            request.getDestination(),
                            request.getDays(),
                            request.getHotel(),
                            request.getAttractions()
                    );
                    ItineraryResponse generated = planningService.generateItinerary(planRequest);
                    if (generated != null && generated.getDays() != null) {
                        itinerary = generated.getDays();
                    }
                } catch (Exception e) {
                    System.err.println("Could not auto-generate balanced itinerary on save: " + e.getMessage());
                }
            }

            trip.setHotelJson(objectMapper.writeValueAsString(request.getHotel()));
            trip.setAttractionsJson(objectMapper.writeValueAsString(request.getAttractions()));
            trip.setItineraryJson(objectMapper.writeValueAsString(itinerary));
            trip.setSelectedFlightJson(objectMapper.writeValueAsString(request.getSelectedFlight()));
            trip.setSelectedTrainJson(objectMapper.writeValueAsString(request.getSelectedTrain()));

            Trip savedTrip = tripRepository.save(trip);
            return mapToResponse(savedTrip);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize trip data", e);
        }
    }

    @Override
    public List<TripResponse> getUserTrips(String username) {
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Trip> trips = tripRepository.findByUserId(user.getId());
        List<TripResponse> responses = new ArrayList<>();

        for (Trip trip : trips) {
            try {
                responses.add(mapToResponse(trip));
            } catch (Exception e) {
                System.err.println("Failed to deserialize trip " + trip.getId() + ": " + e.getMessage());
            }
        }

        return responses;
    }

    private TripResponse mapToResponse(Trip trip) throws JsonProcessingException {
        HotelDTO hotel = trip.getHotelJson() != null ? 
                objectMapper.readValue(trip.getHotelJson(), HotelDTO.class) : null;
        
        SelectedFlightDTO selectedFlight = trip.getSelectedFlightJson() != null ? 
                objectMapper.readValue(trip.getSelectedFlightJson(), SelectedFlightDTO.class) : null;
                
        SelectedTrainDTO selectedTrain = trip.getSelectedTrainJson() != null ? 
                objectMapper.readValue(trip.getSelectedTrainJson(), SelectedTrainDTO.class) : null;
        
        List<SelectedAttractionDTO> attractions = trip.getAttractionsJson() != null ? 
                objectMapper.readValue(trip.getAttractionsJson(), new TypeReference<List<SelectedAttractionDTO>>(){}) : null;
        
        if (attractions != null) {
            for (SelectedAttractionDTO a : attractions) {
                double[] canonical = com.travelplanner.util.LocationRegistry.getCanonicalCoordinates(a.getName());
                if (canonical != null) {
                    a.setLatitude(canonical[0]);
                    a.setLongitude(canonical[1]);
                }
            }
        }

        List<ItineraryDayDTO> itinerary = trip.getItineraryJson() != null ? 
                objectMapper.readValue(trip.getItineraryJson(), new TypeReference<List<ItineraryDayDTO>>(){}) : null;

        if (itinerary != null) {
            for (ItineraryDayDTO day : itinerary) {
                if (day.getAttractions() != null) {
                    for (SelectedAttractionDTO a : day.getAttractions()) {
                        double[] canonical = com.travelplanner.util.LocationRegistry.getCanonicalCoordinates(a.getName());
                        if (canonical != null) {
                            a.setLatitude(canonical[0]);
                            a.setLongitude(canonical[1]);
                        }
                    }
                }
            }
        }

        // Auto-rebalance for existing saved trips that had all attractions in Day 1 or missing itinerary
        if ((itinerary == null || itinerary.isEmpty() || (itinerary.size() == 1 && trip.getDays() > 1))
                && attractions != null && !attractions.isEmpty()) {
            try {
                com.travelplanner.dto.PlanRequest planRequest = new com.travelplanner.dto.PlanRequest(
                        trip.getDestination(),
                        trip.getDays(),
                        hotel,
                        attractions
                );
                ItineraryResponse generated = planningService.generateItinerary(planRequest);
                if (generated != null && generated.getDays() != null) {
                    itinerary = generated.getDays();
                }
            } catch (Exception e) {
                System.err.println("Could not auto-rebalance itinerary in response: " + e.getMessage());
            }
        }

        return new TripResponse(
                trip.getId(),
                trip.getDestination(),
                trip.getDays(),
                trip.getBudget(),
                hotel,
                selectedFlight,
                selectedTrain,
                attractions,
                itinerary
        );
    }
}

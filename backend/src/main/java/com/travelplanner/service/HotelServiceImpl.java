package com.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.dto.HotelDTO;
import com.travelplanner.util.DistanceCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

@Service
public class HotelServiceImpl implements HotelService {

    @Value("${geoapify.api.key:YOUR_API_KEY}")
    private String apiKey;

    private static final String GEOAPIFY_API_URL = "https://api.geoapify.com/v2/places?categories=accommodation.hotel&filter=circle:{lng},{lat},20000&limit=10&apiKey={key}";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public HotelServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<HotelDTO> getHotels(double lat, double lng) {
        try {
            List<HotelDTO> apiHotels = getHotelsFromGeoapify(lat, lng);
            if (apiHotels != null && !apiHotels.isEmpty()) {
                return apiHotels;
            }
        } catch (Exception e) {
            // Log error in a real app, silently falling back to mock data
            System.err.println("Geoapify API failed: " + e.getMessage());
        }
        return getMockHotels(lat, lng);
    }

    @Override
    public List<HotelDTO> getBestHotels(double lat, double lng) {
        List<HotelDTO> hotels = getHotels(lat, lng);

        // 1. Calculate distance and assign score
        for (HotelDTO hotel : hotels) {
            double dist = DistanceCalculator.calculateDistance(lat, lng, hotel.getLatitude(), hotel.getLongitude());
            hotel.setDistance(dist);

            double score = dist;
            if (hotel.getPrice() != null) {
                score += (hotel.getPrice() * 0.1);
            }
            hotel.setScore(score);
        }

        // 2. Use Min Heap (lowest score first)
        PriorityQueue<HotelDTO> minHeap = new PriorityQueue<>(
                (a, b) -> Double.compare(a.getScore(), b.getScore())
        );

        minHeap.addAll(hotels);

        // 3. Poll to get sorted order
        List<HotelDTO> sortedHotels = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            sortedHotels.add(minHeap.poll());
        }

        return sortedHotels;
    }

    private List<HotelDTO> getHotelsFromGeoapify(double lat, double lng) {
        if ("YOUR_API_KEY".equals(apiKey) || apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("Geoapify API key not configured");
        }

        String url = GEOAPIFY_API_URL
                .replace("{lat}", String.valueOf(lat))
                .replace("{lng}", String.valueOf(lng))
                .replace("{key}", apiKey);

        String response = restTemplate.getForObject(url, String.class);
        List<HotelDTO> hotels = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode features = root.path("features");
            
            if (features.isArray()) {
                for (JsonNode node : features) {
                    JsonNode properties = node.path("properties");
                    String name = properties.path("name").asText("Unknown Hotel");
                    double hotelLat = properties.path("lat").asDouble();
                    double hotelLng = properties.path("lon").asDouble();
                    double mockPrice = 1500 + (Math.random() * 8500);
                    mockPrice = Math.round(mockPrice / 100.0) * 100.0; // round to nearest 100
                    
                    hotels.add(new HotelDTO(name, hotelLat, hotelLng, mockPrice));
                    if (hotels.size() >= 10) break;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Geoapify API response", e);
        }

        return hotels;
    }

    private List<HotelDTO> getMockHotels(double lat, double lng) {
        List<HotelDTO> mocks = new ArrayList<>();
        mocks.add(new HotelDTO("City Center Hotel", lat + 0.001, lng + 0.001, 2000.0));
        mocks.add(new HotelDTO("Budget Stay", lat - 0.002, lng + 0.002, 1000.0));
        mocks.add(new HotelDTO("Comfort Inn", lat + 0.003, lng - 0.001, 1500.0));
        return mocks;
    }
}

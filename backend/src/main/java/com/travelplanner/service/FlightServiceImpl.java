package com.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.dto.FlightDTO;
import com.travelplanner.dto.SelectedFlightDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class FlightServiceImpl implements FlightService {

    @Value("${aviationstack.api.key}")
    private String apiKey;

    private static final String AVIATIONSTACK_API_URL = "http://api.aviationstack.com/v1/flights?access_key={key}&dep_iata={source}&arr_iata={destination}";

    private static final Set<String> INDIAN_AIRPORTS = Set.of(
            "BOM", "DEL", "BLR", "GOA", "GOI", "PNQ", "HYD", "MAA", "CCU", "AMD",
            "JAI", "COK", "TRV", "ATQ", "IXC", "LKO", "GAU", "PAT", "BBI", "NAG",
            "IDR", "SXR", "IXB", "VTZ", "VNS", "IXJ", "IXR", "BDQ", "UDR", "RPR",
            "TRZ", "IXM", "CJB", "IXE", "DED", "IXA", "IMF", "DMU", "IXZ"
    );

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public FlightServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<FlightDTO> getFlights(String source, String destination) {
        List<FlightDTO> flights = new ArrayList<>();
        boolean isDomestic = isDomesticIndianRoute(source, destination);

        // Min Heap for ranking based on score = price + durationMinutes (Unit 2 ADS)
        PriorityQueue<FlightWrapper> minHeap = new PriorityQueue<>(Comparator.comparingDouble(w -> w.score));
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        if (apiKey != null && !apiKey.isEmpty() && !"YOUR_API_KEY".equals(apiKey)) {
            try {
                String url = AVIATIONSTACK_API_URL
                        .replace("{key}", apiKey)
                        .replace("{source}", source)
                        .replace("{destination}", destination);

                String response = restTemplate.getForObject(url, String.class);

                if (response != null) {
                    JsonNode root = objectMapper.readTree(response);
                    JsonNode data = root.path("data");

                    if (data.isArray()) {
                        int count = 0;
                        for (JsonNode node : data) {
                            String airline = node.path("airline").path("name").asText(null);
                            String depTimeStr = node.path("departure").path("scheduled").asText(null);
                            String arrTimeStr = node.path("arrival").path("scheduled").asText(null);
                            String depIata = node.path("departure").path("iata").asText(null);
                            String arrIata = node.path("arrival").path("iata").asText(null);

                            if (airline != null && depTimeStr != null && arrTimeStr != null) {
                                // For domestic flights, exclude foreign airlines (codeshare tickets)
                                if (isDomestic && !isIndianDomesticAirline(airline)) {
                                    continue;
                                }

                                long durationMins = 120;
                                String formattedDep = depTimeStr;
                                String formattedArr = arrTimeStr;

                                try {
                                    OffsetDateTime depDt = OffsetDateTime.parse(depTimeStr);
                                    OffsetDateTime arrDt = OffsetDateTime.parse(arrTimeStr);
                                    durationMins = Math.abs(Duration.between(depDt, arrDt).toMinutes());
                                    if (durationMins == 0) durationMins = 120;

                                    formattedDep = depDt.format(timeFormatter);
                                    formattedArr = arrDt.format(timeFormatter);
                                } catch (Exception e) {
                                    formattedDep = "10:00";
                                    formattedArr = "12:15";
                                }

                                double mockPrice = 3200 + (Math.random() * 3500);
                                mockPrice = Math.round(mockPrice * 100.0) / 100.0;

                                double score = mockPrice + durationMins;
                                FlightDTO flight = new FlightDTO(airline, formattedDep, formattedArr, depIata, arrIata, mockPrice);
                                minHeap.offer(new FlightWrapper(flight, score));
                                count++;
                            }

                            if (count >= 15) {
                                break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to fetch flights from Aviationstack API: " + e.getMessage());
            }
        }

        // If domestic route has fewer than 6 flights (due to foreign airline filter or API limits),
        // supplement with realistic domestic scheduled flights
        if (isDomestic && minHeap.size() < 6) {
            List<FlightDTO> domesticOptions = getDomesticScheduledFlights(source, destination);
            for (FlightDTO f : domesticOptions) {
                // Calculate duration in minutes
                long durationMins = calculateDurationMins(f.getDepartureTime(), f.getArrivalTime());
                double score = f.getPrice() + durationMins;
                minHeap.offer(new FlightWrapper(f, score));
            }
        } else if (minHeap.isEmpty()) {
            List<FlightDTO> fallback = getMockFlights(source, destination);
            for (FlightDTO f : fallback) {
                long durationMins = calculateDurationMins(f.getDepartureTime(), f.getArrivalTime());
                minHeap.offer(new FlightWrapper(f, f.getPrice() + durationMins));
            }
        }

        // Poll from Min-Heap (lowest score = highest ranked flight)
        while (!minHeap.isEmpty()) {
            flights.add(minHeap.poll().flight);
        }

        return flights;
    }

    private boolean isDomesticIndianRoute(String src, String dest) {
        if (src == null || dest == null) return false;
        String s = src.trim().toUpperCase();
        String d = dest.trim().toUpperCase();
        return INDIAN_AIRPORTS.contains(s) && INDIAN_AIRPORTS.contains(d);
    }

    private boolean isIndianDomesticAirline(String airline) {
        if (airline == null) return false;
        String lower = airline.toLowerCase();
        return lower.contains("indigo") ||
               lower.contains("air india") ||
               lower.contains("vistara") ||
               lower.contains("spicejet") ||
               lower.contains("akasa") ||
               lower.contains("alliance air") ||
               lower.contains("airasia india");
    }

    private List<FlightDTO> getDomesticScheduledFlights(String source, String destination) {
        List<FlightDTO> list = new ArrayList<>();
        list.add(new FlightDTO("IndiGo", "06:15", "08:25", source, destination, 3450.0));
        list.add(new FlightDTO("Air India", "08:30", "10:45", source, destination, 4200.0));
        list.add(new FlightDTO("Vistara", "11:45", "14:00", source, destination, 4650.0));
        list.add(new FlightDTO("Akasa Air", "14:30", "16:40", source, destination, 3350.0));
        list.add(new FlightDTO("SpiceJet", "17:15", "19:35", source, destination, 3600.0));
        list.add(new FlightDTO("Air India", "19:00", "21:15", source, destination, 4800.0));
        list.add(new FlightDTO("IndiGo", "21:30", "23:45", source, destination, 3850.0));
        return list;
    }

    private long calculateDurationMins(String dep, String arr) {
        try {
            String[] depParts = dep.split(":");
            String[] arrParts = arr.split(":");
            int depMin = Integer.parseInt(depParts[0]) * 60 + Integer.parseInt(depParts[1]);
            int arrMin = Integer.parseInt(arrParts[0]) * 60 + Integer.parseInt(arrParts[1]);
            int diff = arrMin - depMin;
            return diff > 0 ? diff : diff + 1440;
        } catch (Exception e) {
            return 130;
        }
    }

    @Override
    public SelectedFlightDTO processSelectedFlight(SelectedFlightDTO flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Flight data cannot be null");
        }
        if (flight.getAirline() == null || flight.getAirline().isEmpty()) {
            throw new IllegalArgumentException("Airline is required");
        }
        if (flight.getSource() == null || flight.getDestination() == null) {
            throw new IllegalArgumentException("Source and destination are required");
        }
        return flight;
    }

    private List<FlightDTO> getMockFlights(String source, String destination) {
        List<FlightDTO> mocks = new ArrayList<>();
        double basePrice = 4500.0;
        mocks.add(new FlightDTO("Air India", "08:00", "10:30", source, destination, basePrice + 1200));
        mocks.add(new FlightDTO("IndiGo", "11:15", "13:20", source, destination, basePrice + 500));
        mocks.add(new FlightDTO("Vistara", "14:45", "17:10", source, destination, basePrice + 1800));
        mocks.add(new FlightDTO("SpiceJet", "18:30", "20:45", source, destination, basePrice));
        mocks.add(new FlightDTO("Akasa Air", "21:00", "23:15", source, destination, basePrice + 300));
        return mocks;
    }

    private static class FlightWrapper {
        FlightDTO flight;
        double score;

        FlightWrapper(FlightDTO flight, double score) {
            this.flight = flight;
            this.score = score;
        }
    }
}

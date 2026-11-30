package com.travelplanner.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.dto.AttractionDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AIServiceImpl implements AIService {

    @Value("${ai.api.key:YOUR_API_KEY}")
    private String apiKey;

    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AIServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<AttractionDTO> fetchAttractions(String destination, int days, double budget) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String prompt = String.format("Suggest top 8 authentic tourist attractions in %s for %d days within budget %.2f. " +
                            "For each attraction, provide:\n- name (exact landmark name in %s)\n- short description\n- accurate real-world latitude and longitude\n" +
                            "Return ONLY a valid JSON array of objects with keys 'name', 'description', 'latitude', and 'longitude'. Do not wrap it in markdown blocks, just pure JSON array.",
                    destination, days, budget, destination);

            Map<String, Object> requestBody = Map.of(
                    "model", "qwen/qwen3.8-27b",
                    "messages", List.of(
                            Map.of("role", "system", "content", "You are a professional travel geographer. You provide verified, real-world tourist attractions with authentic coordinates. You only output valid JSON arrays. Do not output anything else."),
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.5
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(API_URL, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode rootNode = objectMapper.readTree(response.getBody());
                String content = rootNode.path("choices").get(0).path("message").path("content").asText();
                if (content != null) {
                    content = content.trim();
                    if (content.startsWith("```")) {
                        content = content.replaceAll("^```(?:json)?\\s*", "").replaceAll("\\s*```$", "").trim();
                    }
                    int startIdx = content.indexOf('[');
                    int endIdx = content.lastIndexOf(']');
                    if (startIdx >= 0 && endIdx > startIdx) {
                        content = content.substring(startIdx, endIdx + 1);
                    }
                    List<AttractionDTO> parsed = objectMapper.readValue(content, new TypeReference<List<AttractionDTO>>() {});
                    if (parsed != null && !parsed.isEmpty()) {
                        // Apply canonical landmark geocoding to fix any hallucinated coordinates
                        for (AttractionDTO a : parsed) {
                            double[] canonical = com.travelplanner.util.LocationRegistry.getCanonicalCoordinates(a.getName());
                            if (canonical != null) {
                                a.setLatitude(canonical[0]);
                                a.setLongitude(canonical[1]);
                            }
                        }
                        return parsed;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching attractions from AI: " + e.getMessage());
        }
        return getFallbackAttractions(destination);
    }

    private List<AttractionDTO> getFallbackAttractions(String destination) {
        List<AttractionDTO> list = new ArrayList<>();
        String destLower = destination != null ? destination.toLowerCase().trim() : "";

        if (destLower.contains("pune") || destLower.contains("poona")) {
            list.add(new AttractionDTO("Shaniwar Wada", "Historic 18th-century fortification, once the majestic seat of the Peshwas of the Maratha Empire.", 18.5196, 73.8553));
            list.add(new AttractionDTO("Dagdusheth Halwai Ganpati Temple", "Highly revered Hindu temple attracting thousands of pilgrims and tourists daily.", 18.5165, 73.8561));
            list.add(new AttractionDTO("Raja Dinkar Kelkar Museum", "Fascinating museum displaying rare artifacts, musical instruments, and Maratha sculptures.", 18.5108, 73.8543));
            list.add(new AttractionDTO("Sarasbaug & Parvati Hill", "Picturesque historic hilltop offering sweeping views of Pune and ancient Peshwa temples.", 18.4965, 73.8475));
            list.add(new AttractionDTO("Rajiv Gandhi Zoological Park (Katraj Zoo)", "Expansive 130-acre wildlife park and snake sanctuary located at Katraj in South Pune.", 18.4485, 73.8588));
            list.add(new AttractionDTO("Aga Khan Palace", "Italian arch-adorned historic palace and national monument where Mahatma Gandhi was interned.", 18.5523, 73.9015));
            list.add(new AttractionDTO("Chaturshringi Temple", "Revered hillside Hindu temple situated on Senapati Bapat Road.", 18.5388, 73.8285));
            list.add(new AttractionDTO("Sinhagad Fort", "Iconic historic hill fortress perched 1,300 meters above sea level with scenic trekking trails.", 18.3663, 73.7559));
        } else if (destLower.contains("goa")) {
            list.add(new AttractionDTO("Fort Aguada", "A well-preserved 17th-century Portuguese fort overlooking the Arabian Sea.", 15.4989, 73.7686));
            list.add(new AttractionDTO("Baga Beach", "Famous for its vibrant nightlife, water sports, and beach shacks.", 15.5553, 73.7517));
            list.add(new AttractionDTO("Basilica of Bom Jesus", "UNESCO World Heritage site holding the mortal remains of St. Francis Xavier.", 15.5009, 73.9116));
            list.add(new AttractionDTO("Dudhsagar Falls", "A majestic four-tiered waterfall on the Mandovi River amidst lush greenery.", 15.3144, 74.3143));
            list.add(new AttractionDTO("Anjuna Flea Market", "Popular beachfront market famous for souvenirs, apparel, and live music.", 15.5828, 73.7438));
            list.add(new AttractionDTO("Chapora Fort", "Historic fort with panoramic views of Vagator Beach made famous by Bollywood.", 15.6058, 73.7380));
        } else if (destLower.contains("mumbai") || destLower.contains("bombay")) {
            list.add(new AttractionDTO("Gateway of India", "Iconic 20th-century arch monument overlooking the Arabian Sea harbor.", 18.9220, 72.8347));
            list.add(new AttractionDTO("Marine Drive", "3.6-kilometer-long boulevard along the coastline, known as the Queen's Necklace.", 18.9432, 72.8230));
            list.add(new AttractionDTO("Elephanta Caves", "Ancient rock-cut cave temples dedicated to Lord Shiva on Elephanta Island.", 18.9633, 72.9315));
            list.add(new AttractionDTO("Chhatrapati Shivaji Maharaj Terminus", "Historic UNESCO railway station showcasing Victorian Gothic revival architecture.", 18.9401, 72.8354));
            list.add(new AttractionDTO("Juhu Beach", "Famous lively beach renowned for street food, sunsets, and celebrity homes.", 19.0988, 72.8264));
        } else if (destLower.contains("delhi")) {
            list.add(new AttractionDTO("India Gate", "Grand war memorial arch situated along the Rajpath.", 28.6129, 77.2295));
            list.add(new AttractionDTO("Red Fort", "Historic 17th-century Mughal fortress made of massive red sandstone.", 28.6562, 77.2410));
            list.add(new AttractionDTO("Qutub Minar", "73-meter tall victory tower and UNESCO World Heritage Site.", 28.5245, 77.1855));
            list.add(new AttractionDTO("Lotus Temple", "Baháʼí House of Worship famous for its flower-like lotus architecture.", 28.5535, 77.2588));
            list.add(new AttractionDTO("Humayun's Tomb", "Magnificent precursor to the Taj Mahal built in the 16th century.", 28.5933, 77.2507));
        } else if (destLower.contains("jaipur")) {
            list.add(new AttractionDTO("Hawa Mahal", "The iconic Palace of Winds with 953 intricate honeycomb windows.", 26.9239, 75.8267));
            list.add(new AttractionDTO("Amber Palace", "Majestic hilltop fort with opulent courtyards and Sheesh Mahal mirror palace.", 26.9855, 75.8513));
            list.add(new AttractionDTO("City Palace", "Royal residence complex with museum, gardens, and Rajasthani architecture.", 26.9258, 75.8237));
            list.add(new AttractionDTO("Jantar Mantar", "18th-century astronomical observatory featuring the world's largest stone sundial.", 26.9248, 75.8246));
            list.add(new AttractionDTO("Jal Mahal", "Serene water palace set in the middle of Man Sagar Lake.", 26.9656, 75.8457));
        } else {
            // General attractions for any destination
            list.add(new AttractionDTO(destination + " City Center", "Vibrant central district with shopping, local cuisine, and culture.", 15.500, 73.800));
            list.add(new AttractionDTO(destination + " Heritage Museum", "Preserving local history, art, and archaeological treasures.", 15.510, 73.810));
            list.add(new AttractionDTO(destination + " Botanical Gardens", "Tranquil green sanctuary with native flora and scenic walking trails.", 15.490, 73.790));
            list.add(new AttractionDTO(destination + " Sunset Point", "Popular scenic viewpoint offering sweeping panoramic sunset vistas.", 15.520, 73.780));
            list.add(new AttractionDTO(destination + " Cultural Bazaar", "Bustling marketplace featuring artisan crafts, spices, and street dining.", 15.505, 73.820));
        }
        return list;
    }
}

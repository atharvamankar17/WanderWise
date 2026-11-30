package com.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.dto.*;
import com.travelplanner.model.Recommendation;
import com.travelplanner.model.User;
import com.travelplanner.repository.RecommendationRepository;
import com.travelplanner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatServiceImpl implements ChatService {

    @Value("${ai.api.key:YOUR_API_KEY}")
    private String apiKey;

    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String PRIMARY_MODEL = "qwen/qwen3.8-27b";
    private static final String FALLBACK_MODEL = "openai/gpt-oss-120b";

    private final UserRepository userRepository;
    private final TripService tripService;
    private final RecommendationRepository recommendationRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public ChatServiceImpl(UserRepository userRepository,
                           TripService tripService,
                           RecommendationRepository recommendationRepository,
                           RestTemplate restTemplate,
                           ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.tripService = tripService;
        this.recommendationRepository = recommendationRepository;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatResponse processChat(ChatRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + userEmail));

        // 1. Fetch user's saved trips
        List<TripResponse> savedTrips = tripService.getUserTrips(userEmail);
        if (savedTrips == null) {
            savedTrips = Collections.emptyList();
        }

        // 2. Fetch community recommendations contributed by this user
        List<Recommendation> userRecs = Collections.emptyList();
        try {
            userRecs = recommendationRepository.findByUserId(user.getId());
            if (userRecs == null) userRecs = Collections.emptyList();
        } catch (Exception e) {
            // Ignore if recs fail
        }

        // 3. Extract non-confidential travel preferences and facts
        List<String> pastDestinations = savedTrips.stream()
                .map(TripResponse::getDestination)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        // 4. Build comprehensive Knowledge Base
        String systemKnowledgePrompt = buildSystemKnowledgePrompt(user, savedTrips, userRecs, request.getCurrentTripContext());

        // 5. Build full messages payload for Groq
        List<Map<String, String>> groqMessages = new ArrayList<>();
        groqMessages.add(Map.of("role", "system", "content", systemKnowledgePrompt));

        if (request.getMessages() != null) {
            for (ChatMessage msg : request.getMessages()) {
                if (msg.getContent() != null && !msg.getContent().trim().isEmpty()) {
                    String role = (msg.getRole() != null && msg.getRole().equalsIgnoreCase("assistant")) ? "assistant" : "user";
                    groqMessages.add(Map.of("role", role, "content", msg.getContent().trim()));
                }
            }
        }

        // 6. Call Groq API with failover
        String replyText = callGroqWithFallback(groqMessages);

        ChatResponse response = new ChatResponse();
        response.setReply(replyText);
        response.setUserName(user.getName() != null ? user.getName() : "Traveler");
        response.setSavedTripsCount(savedTrips.size());
        response.setPastDestinations(pastDestinations);
        return response;
    }

    private String buildSystemKnowledgePrompt(User user,
                                              List<TripResponse> savedTrips,
                                              List<Recommendation> userRecs,
                                              Map<String, Object> currentTripContext) {
        StringBuilder sb = new StringBuilder();

        sb.append("You are WanderWise AI, the personal, hyper-intelligent travel concierge for Wanderly.\n");
        sb.append("You assist the user in planning unforgettable journeys, optimizing itineraries, comparing travel modes, managing budgets, and discovering hidden gems.\n\n");

        sb.append("=== STRICT PRIVACY & SECURITY GUARDRAILS ===\n");
        sb.append("- NEVER reveal or mention database IDs, passwords, password hashes, auth tokens, or technical system details.\n");
        sb.append("- Only discuss travel information: destinations, hotels, itineraries, attractions, transportation, and budgets.\n\n");

        sb.append("=== TRAVELER PROFILE (PERSONAL KNOWLEDGE BASE) ===\n");
        sb.append("Name: ").append(user.getName() != null ? user.getName() : "Traveler").append("\n");

        if (savedTrips.isEmpty()) {
            sb.append("Saved Trips: None yet. This is a new traveler! Welcoming them warmly and help them plan their very first adventure.\n");
        } else {
            sb.append("Total Saved Trips: ").append(savedTrips.size()).append("\n");
            sb.append("Detailed Travel History:\n");
            for (int i = 0; i < savedTrips.size(); i++) {
                TripResponse t = savedTrips.get(i);
                sb.append("  Trip #").append(i + 1).append(":\n");
                sb.append("    - Destination: ").append(t.getDestination()).append("\n");
                sb.append("    - Duration: ").append(t.getDays()).append(" days\n");
                sb.append("    - Total Budget: ₹").append(String.format("%.2f", t.getBudget())).append("\n");

                if (t.getHotel() != null && t.getHotel().getName() != null) {
                    sb.append("    - Hotel Stayed/Chosen: ").append(t.getHotel().getName())
                      .append(" (₹").append(String.format("%.2f", t.getHotel().getPrice())).append("/night)\n");
                }
                if (t.getSelectedFlight() != null && t.getSelectedFlight().getAirline() != null) {
                    sb.append("    - Flight: ").append(t.getSelectedFlight().getAirline())
                      .append(" (₹").append(String.format("%.2f", t.getSelectedFlight().getPrice())).append(")\n");
                }
                if (t.getSelectedTrain() != null && t.getSelectedTrain().getTrainName() != null) {
                    sb.append("    - Train: ").append(t.getSelectedTrain().getTrainName())
                      .append(" (₹").append(String.format("%.2f", t.getSelectedTrain().getPrice())).append(")\n");
                }
                if (t.getAttractions() != null && !t.getAttractions().isEmpty()) {
                    List<String> names = t.getAttractions().stream()
                            .map(SelectedAttractionDTO::getName)
                            .filter(Objects::nonNull)
                            .limit(6)
                            .collect(Collectors.toList());
                    sb.append("    - Attractions Visited: ").append(String.join(", ", names)).append("\n");
                }
            }
        }

        if (userRecs != null && !userRecs.isEmpty()) {
            sb.append("\nAttractions Recommended by the User to Community:\n");
            for (Recommendation r : userRecs) {
                sb.append("  - ").append(r.getAttractionName())
                  .append(" in ").append(r.getDestination())
                  .append(": ").append(r.getDescription() != null ? r.getDescription() : "").append("\n");
            }
        }

        if (currentTripContext != null && !currentTripContext.isEmpty()) {
            sb.append("\n=== CURRENT ACTIVE TRIP DRAFT ===\n");
            sb.append("The user is actively planning this right now:\n");
            currentTripContext.forEach((k, v) -> {
                if (v != null) sb.append("  - ").append(k).append(": ").append(v).append("\n");
            });
        }

        sb.append("\n=== WANDERWISE SYSTEM CAPABILITIES ===\n");
        sb.append("- Hotel Centroid Selection: Places hotels closest to the geometric center of chosen attractions to minimize travel.\n");
        sb.append("- QuadTree Spatial Indexing: Prunes radius queries in O(log N) avoiding excessive travel between spots.\n");
        sb.append("- Balanced Daily Clustering: Splits attractions evenly across days (max ceil(N/days) per day) to avoid burnout.\n");
        sb.append("- Greedy TSP Routing: Orders attractions daily starting from the hotel to form the most efficient round-trip path.\n");
        sb.append("- Min-Heap Transport Ranking: Evaluates options balancing price and travel duration (Score = Price + 100 * Hours).\n\n");

        sb.append("=== INSTRUCTIONS TO AI CONCIERGE ===\n");
        sb.append("1. Answer questions directly using the traveler's personal history when asked (e.g., 'What was my budget in Goa?' or 'Where did I stay in Manali?').\n");
        sb.append("2. When suggesting new destinations or activities, connect them to their past travel style, preferences, and budgets.\n");
        sb.append("3. FORMATTING IS CRITICAL: Format responses cleanly with neat spacing.\n");
        sb.append("   - Use clean section headers (e.g. '🏖️ Trip Recap' or '✨ Recommended Next Destinations'). Do NOT use raw '###' hashes.\n");
        sb.append("   - Use bullet points with unicode dots (• ) rather than raw asterisks (*).\n");
        sb.append("   - Bold key labels clearly (e.g. • **Duration:** 3 Days, • **Hotel:** Taj Exotica (₹6,500/night), • **Budget:** ₹25,000).\n");
        sb.append("   - Keep paragraphs separated with clean blank lines so they are easy to read on mobile and desktop.\n");
        sb.append("4. Keep responses engaging, supportive, and grounded in real-world feasibility.\n");

        return sb.toString();
    }

    private String callGroqWithFallback(List<Map<String, String>> messages) {
        List<String> modelsToTry = List.of(PRIMARY_MODEL, FALLBACK_MODEL, "openai/gpt-oss-20b");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        for (String model : modelsToTry) {
            try {
                Map<String, Object> requestBody = Map.of(
                        "model", model,
                        "messages", messages,
                        "temperature", 0.7,
                        "max_tokens", 800
                );

                HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
                ResponseEntity<String> response = restTemplate.postForEntity(API_URL, entity, String.class);

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode rootNode = objectMapper.readTree(response.getBody());
                    JsonNode choicesNode = rootNode.path("choices");
                    if (choicesNode.isArray() && choicesNode.size() > 0) {
                        String content = choicesNode.get(0).path("message").path("content").asText();
                        if (content != null && !content.trim().isEmpty()) {
                            return content.trim();
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Groq model " + model + " failed: " + e.getMessage());
            }
        }

        return "I'm having a momentary connection glitch reaching the flight towers. Could you please repeat that question?";
    }
}

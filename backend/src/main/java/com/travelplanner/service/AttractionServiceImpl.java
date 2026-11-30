package com.travelplanner.service;

import com.travelplanner.dto.AttractionDTO;
import com.travelplanner.dto.AttractionResponse;
import com.travelplanner.dto.RecommendationResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttractionServiceImpl implements AttractionService {

    private final AIService aiService;
    private final RecommendationService recommendationService;
    private final RankingService rankingService;

    public AttractionServiceImpl(AIService aiService, RecommendationService recommendationService, RankingService rankingService) {
        this.aiService = aiService;
        this.recommendationService = recommendationService;
        this.rankingService = rankingService;
    }

    @Override
    public List<AttractionResponse> getAllAttractions(String destination, int days, double budget) {
        // 1. Fetch from AI
        List<AttractionDTO> aiAttractions = aiService.fetchAttractions(destination, days, budget);
        
        // 2. Fetch from DB
        List<RecommendationResponse> userRecommendations = recommendationService.getRecommendationsByDestination(destination);

        // 3. Merge Using HashMap (preserve insertion order with LinkedHashMap)
        Map<String, AttractionResponse> mergedMap = new LinkedHashMap<>();

        if (aiAttractions != null) {
            for (AttractionDTO ai : aiAttractions) {
                double lat = ai.getLatitude();
                double lng = ai.getLongitude();
                double[] canonical = com.travelplanner.util.LocationRegistry.getCanonicalCoordinates(ai.getName());
                if (canonical != null) {
                    lat = canonical[0];
                    lng = canonical[1];
                }

                String imageUrl = com.travelplanner.util.LocationRegistry.getLandmarkImageUrl(ai.getName(), destination);
                String key = (ai.getName() + "-" + destination).toLowerCase().replaceAll("\\s+", "");
                mergedMap.put(key, new AttractionResponse(
                        ai.getName(),
                        ai.getDescription(),
                        lat,
                        lng,
                        "AI",
                        0.0,
                        imageUrl
                ));
            }
        }

        if (userRecommendations != null) {
            for (RecommendationResponse rec : userRecommendations) {
                double lat = rec.getLatitude();
                double lng = rec.getLongitude();
                double[] canonical = com.travelplanner.util.LocationRegistry.getCanonicalCoordinates(rec.getAttractionName());
                if (canonical != null) {
                    lat = canonical[0];
                    lng = canonical[1];
                }

                String imageUrl = com.travelplanner.util.LocationRegistry.getLandmarkImageUrl(rec.getAttractionName(), destination);
                String key = (rec.getAttractionName() + "-" + destination).toLowerCase().replaceAll("\\s+", "");
                mergedMap.put(key, new AttractionResponse(
                        rec.getAttractionName(),
                        rec.getDescription(),
                        lat,
                        lng,
                        "USER",
                        0.0,
                        imageUrl
                ));
            }
        }

        List<AttractionResponse> unrankedList = new ArrayList<>(mergedMap.values());
        return rankingService.rankAttractions(unrankedList);
    }
}

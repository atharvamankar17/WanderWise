package com.travelplanner.service;

import com.travelplanner.dto.RecommendationRequest;
import com.travelplanner.dto.RecommendationResponse;
import com.travelplanner.model.Recommendation;
import com.travelplanner.model.User;
import com.travelplanner.repository.RecommendationRepository;
import com.travelplanner.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final UserRepository userRepository;

    public RecommendationServiceImpl(RecommendationRepository recommendationRepository, UserRepository userRepository) {
        this.recommendationRepository = recommendationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void addRecommendation(RecommendationRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Recommendation recommendation = new Recommendation();
        recommendation.setDestination(request.getDestination());
        recommendation.setAttractionName(request.getAttractionName());
        recommendation.setDescription(request.getDescription());
        recommendation.setLatitude(request.getLatitude());
        recommendation.setLongitude(request.getLongitude());
        recommendation.setUser(user);

        recommendationRepository.save(recommendation);
    }

    @Override
    public List<RecommendationResponse> getRecommendationsByDestination(String destination) {
        List<Recommendation> recommendations = recommendationRepository.findByDestinationIgnoreCase(destination);
        return recommendations.stream().map(rec -> new RecommendationResponse(
                rec.getAttractionName(),
                rec.getDescription(),
                rec.getLatitude(),
                rec.getLongitude(),
                rec.getUser().getName()
        )).collect(Collectors.toList());
    }

    @Override
    public List<RecommendationResponse> getAllRecommendations() {
        List<Recommendation> recommendations = recommendationRepository.findAll();
        return recommendations.stream().map(rec -> new RecommendationResponse(
                rec.getAttractionName(),
                rec.getDescription(),
                rec.getLatitude(),
                rec.getLongitude(),
                rec.getUser().getName()
        )).collect(Collectors.toList());
    }
}

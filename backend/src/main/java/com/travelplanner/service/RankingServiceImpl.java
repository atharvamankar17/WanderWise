package com.travelplanner.service;

import com.travelplanner.dto.AttractionResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

@Service
public class RankingServiceImpl implements RankingService {

    @Override
    public List<AttractionResponse> rankAttractions(List<AttractionResponse> attractions) {
        if (attractions == null || attractions.isEmpty()) {
            return new ArrayList<>();
        }

        // 1. Assign score to each attraction
        for (AttractionResponse attraction : attractions) {
            double score = 5.0; // Base score
            if ("USER".equalsIgnoreCase(attraction.getSource())) {
                score += 2.0; // Bonus for user recommendations
            }
            attraction.setScore(score);
        }

        // 2. Insert into PriorityQueue (Max Heap - highest score first)
        PriorityQueue<AttractionResponse> maxHeap = new PriorityQueue<>(
                (a, b) -> Double.compare(b.getScore(), a.getScore())
        );

        maxHeap.addAll(attractions);

        // 3. Poll elements to create sorted list
        List<AttractionResponse> rankedList = new ArrayList<>();
        while (!maxHeap.isEmpty()) {
            rankedList.add(maxHeap.poll());
        }

        return rankedList;
    }
}

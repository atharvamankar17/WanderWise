package com.travelplanner.travel.service;

import com.travelplanner.travel.dto.FlightDTO;
import com.travelplanner.travel.dto.TrainDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Ranking engine for travel options using a Min Heap (PriorityQueue).
 *
 * Scoring formula:
 *   score = price + (duration * DURATION_WEIGHT)
 *
 * Lower score = better option.
 * The duration weight penalizes longer travel times, making
 * a 2-hour flight at ₹5000 comparable to a 12-hour train at ₹1500.
 */
@Service
public class TravelRankingService {

    /**
     * Weight multiplier for duration in the scoring formula.
     * A value of 100 means each additional hour of travel
     * adds ₹100 equivalent to the score.
     */
    private static final double DURATION_WEIGHT = 100.0;

    /**
     * Ranks flights using a Min Heap.
     * Assigns a composite score to each flight, then extracts them
     * in ascending order (best option first).
     *
     * @param flights unranked flight list
     * @return flights sorted by score (lowest = best)
     */
    public List<FlightDTO> rankFlights(List<FlightDTO> flights) {
        if (flights == null || flights.isEmpty()) {
            return new ArrayList<>();
        }

        // Assign scores
        for (FlightDTO flight : flights) {
            double score = flight.getPrice() + (flight.getDuration() * DURATION_WEIGHT);
            score = Math.round(score * 100.0) / 100.0;
            flight.setScore(score);
        }

        // Min Heap: lowest score = best option
        PriorityQueue<FlightDTO> minHeap = new PriorityQueue<>(
                Comparator.comparingDouble(FlightDTO::getScore)
        );
        minHeap.addAll(flights);

        // Extract in ranked order
        List<FlightDTO> ranked = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            ranked.add(minHeap.poll());
        }

        return ranked;
    }

    /**
     * Ranks trains using a Min Heap.
     * Same scoring formula as flights.
     *
     * @param trains unranked train list
     * @return trains sorted by score (lowest = best)
     */
    public List<TrainDTO> rankTrains(List<TrainDTO> trains) {
        if (trains == null || trains.isEmpty()) {
            return new ArrayList<>();
        }

        // Assign scores
        for (TrainDTO train : trains) {
            double score = train.getPrice() + (train.getDuration() * DURATION_WEIGHT);
            score = Math.round(score * 100.0) / 100.0;
            train.setScore(score);
        }

        // Min Heap: lowest score = best option
        PriorityQueue<TrainDTO> minHeap = new PriorityQueue<>(
                Comparator.comparingDouble(TrainDTO::getScore)
        );
        minHeap.addAll(trains);

        // Extract in ranked order
        List<TrainDTO> ranked = new ArrayList<>();
        while (!minHeap.isEmpty()) {
            ranked.add(minHeap.poll());
        }

        return ranked;
    }
}

package com.travelplanner.service;

import com.travelplanner.dto.TrainDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TrainServiceImpl implements TrainService {

    @Autowired
    private TrainDataLoader trainDataLoader;

    @Override
    public List<TrainDTO> getTrains(String source, String destination) {
        List<TrainDTO> allTrains = trainDataLoader.getAllTrains();
        
        // Return empty list if no data or invalid params
        if (allTrains == null || source == null || destination == null) {
            return List.of();
        }

        // Get current day abbreviation (e.g., "MON", "TUE")
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        String currentDay = today.name().substring(0, 3);

        List<TrainDTO> filteredTrains = allTrains.stream()
                .filter(train -> train.getSource() != null && train.getDestination() != null)
                .filter(train -> 
                        train.getSource().equalsIgnoreCase(source) &&
                        train.getDestination().equalsIgnoreCase(destination) &&
                        train.getDaysOfOperation() != null &&
                        train.getDaysOfOperation().contains(currentDay)
                )
                .collect(Collectors.toList());

        // Comparator: Score = price + durationMinutes
        java.util.Comparator<TrainDTO> comparator = (t1, t2) -> {
            double score1 = t1.getPrice() + t1.getDurationMinutes();
            double score2 = t2.getPrice() + t2.getDurationMinutes();
            return Double.compare(score1, score2);
        };

        // Create Min Heap
        java.util.PriorityQueue<TrainDTO> minHeap = new java.util.PriorityQueue<>(comparator);

        // Insert into Heap
        minHeap.addAll(filteredTrains);

        // Extract sorted list
        List<TrainDTO> sortedTrains = new java.util.ArrayList<>();
        while (!minHeap.isEmpty()) {
            sortedTrains.add(minHeap.poll());
        }

        if (sortedTrains.isEmpty()) {
            return getMockTrains(source, destination);
        }

        return sortedTrains;
    }

    @Override
    public com.travelplanner.dto.SelectedTrainDTO processSelectedTrain(com.travelplanner.dto.SelectedTrainDTO train) {
        if (train == null) {
            throw new IllegalArgumentException("Train data cannot be null");
        }
        if (train.getTrainNumber() == null || train.getTrainNumber().isEmpty()) {
            throw new IllegalArgumentException("Train number is required");
        }
        if (train.getSource() == null || train.getDestination() == null) {
            throw new IllegalArgumentException("Source and destination are required");
        }
        // Return validated train
        return train;
    }

    private List<TrainDTO> getMockTrains(String source, String destination) {
        List<TrainDTO> mocks = new java.util.ArrayList<>();
        double basePrice = 800.0;
        mocks.add(new TrainDTO("Shatabdi Express", "12001", source, destination, "06:00", "12:30", 390, basePrice + 400, "CC", java.util.List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"), 120));
        mocks.add(new TrainDTO("Rajdhani Express", "12951", source, destination, "16:30", "22:15", 345, basePrice + 800, "3A", java.util.List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"), 45));
        mocks.add(new TrainDTO("Duronto Express", "12239", source, destination, "23:15", "06:00", 405, basePrice + 600, "2A", java.util.List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"), 22));
        mocks.add(new TrainDTO("Garib Rath", "12909", source, destination, "17:00", "23:45", 405, basePrice, "3A", java.util.List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"), 200));
        return mocks;
    }
}

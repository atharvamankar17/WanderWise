package com.travelplanner.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travelplanner.dto.TrainDTO;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class TrainDataLoader {

    private List<TrainDTO> allTrains = new ArrayList<>();
    private final ObjectMapper objectMapper;

    public TrainDataLoader(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void loadTrainData() {
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("trains.json");
            
            if (inputStream == null) {
                System.err.println("Warning: trains.json not found in classpath. Train data will be empty.");
                return;
            }

            allTrains = objectMapper.readValue(inputStream, new TypeReference<List<TrainDTO>>() {});
            System.out.println("Train dataset loaded successfully. Total records: " + allTrains.size());
            
        } catch (Exception e) {
            System.err.println("Failed to load train dataset: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<TrainDTO> getAllTrains() {
        // Return an unmodifiable view to prevent external mutation
        return Collections.unmodifiableList(allTrains);
    }
}

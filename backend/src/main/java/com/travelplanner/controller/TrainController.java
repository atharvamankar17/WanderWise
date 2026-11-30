package com.travelplanner.controller;

import com.travelplanner.dto.SelectedTrainDTO;
import com.travelplanner.dto.TrainDTO;
import com.travelplanner.service.TrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trains")
public class TrainController {

    @Autowired
    private TrainService trainService;

    @GetMapping
    public ResponseEntity<List<TrainDTO>> getTrains(
            @RequestParam String source,
            @RequestParam String destination) {
        
        List<TrainDTO> trains = trainService.getTrains(source, destination);
        return ResponseEntity.ok(trains);
    }

    @PostMapping("/select")
    public ResponseEntity<SelectedTrainDTO> selectTrain(@RequestBody SelectedTrainDTO train) {
        try {
            SelectedTrainDTO processedTrain = trainService.processSelectedTrain(train);
            return ResponseEntity.ok(processedTrain);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}

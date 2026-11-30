package com.travelplanner.service;

import com.travelplanner.dto.SelectedTrainDTO;
import com.travelplanner.dto.TrainDTO;
import java.util.List;

public interface TrainService {
    List<TrainDTO> getTrains(String source, String destination);
    SelectedTrainDTO processSelectedTrain(SelectedTrainDTO train);
}

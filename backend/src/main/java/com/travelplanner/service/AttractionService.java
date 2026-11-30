package com.travelplanner.service;

import com.travelplanner.dto.AttractionResponse;
import java.util.List;

public interface AttractionService {
    List<AttractionResponse> getAllAttractions(String destination, int days, double budget);
}

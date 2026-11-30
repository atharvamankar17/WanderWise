package com.travelplanner.service;

import com.travelplanner.dto.AttractionDTO;
import java.util.List;

public interface AIService {
    List<AttractionDTO> fetchAttractions(String destination, int days, double budget);
}

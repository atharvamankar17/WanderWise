package com.travelplanner.service;

import com.travelplanner.dto.SelectedAttractionsRequest;
import com.travelplanner.dto.SelectedAttractionDTO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AttractionSelectionServiceImpl implements AttractionSelectionService {

    @Override
    public Map<String, Object> processSelectedAttractions(SelectedAttractionsRequest request) {
        if (request.getAttractions() == null || request.getAttractions().isEmpty()) {
            throw new IllegalArgumentException("Attractions list cannot be empty");
        }

        for (SelectedAttractionDTO attr : request.getAttractions()) {
            if (attr.getLatitude() == 0 && attr.getLongitude() == 0) {
                throw new IllegalArgumentException("Coordinates must exist for attraction: " + attr.getName());
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Attractions successfully received and validated");
        response.put("attractions", request.getAttractions());

        return response;
    }
}

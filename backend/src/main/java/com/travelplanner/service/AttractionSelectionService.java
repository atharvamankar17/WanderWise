package com.travelplanner.service;

import com.travelplanner.dto.SelectedAttractionsRequest;
import java.util.Map;

public interface AttractionSelectionService {
    Map<String, Object> processSelectedAttractions(SelectedAttractionsRequest request);
}

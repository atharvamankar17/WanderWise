package com.travelplanner.service;

import com.travelplanner.dto.AttractionResponse;

import java.util.List;

public interface RankingService {
    List<AttractionResponse> rankAttractions(List<AttractionResponse> attractions);
}

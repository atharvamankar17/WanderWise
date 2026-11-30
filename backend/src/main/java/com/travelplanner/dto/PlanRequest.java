package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanRequest {
    private String destination;
    private int days;
    private HotelDTO hotel;
    private List<SelectedAttractionDTO> attractions;
}

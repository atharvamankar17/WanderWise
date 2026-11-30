package com.travelplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SelectedAttractionsRequest {
    private String destination;
    private int days;
    private double budget;
    private List<SelectedAttractionDTO> attractions;
}

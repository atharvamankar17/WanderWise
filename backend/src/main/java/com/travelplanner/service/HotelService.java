package com.travelplanner.service;

import com.travelplanner.dto.HotelDTO;
import java.util.List;

public interface HotelService {
    List<HotelDTO> getHotels(double lat, double lng);
    List<HotelDTO> getBestHotels(double lat, double lng);
}

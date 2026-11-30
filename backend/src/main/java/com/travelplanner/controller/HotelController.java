package com.travelplanner.controller;

import com.travelplanner.dto.HotelDTO;
import com.travelplanner.service.HotelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public ResponseEntity<List<HotelDTO>> getHotels(
            @RequestParam double lat,
            @RequestParam double lng) {
        return ResponseEntity.ok(hotelService.getHotels(lat, lng));
    }

    @GetMapping("/best")
    public ResponseEntity<List<HotelDTO>> getBestHotels(
            @RequestParam double lat,
            @RequestParam double lng) {
        return ResponseEntity.ok(hotelService.getBestHotels(lat, lng));
    }
}

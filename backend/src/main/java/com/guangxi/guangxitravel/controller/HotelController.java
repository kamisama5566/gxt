package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Hotel;
import com.guangxi.guangxitravel.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotels")
@CrossOrigin(origins = "*")
public class HotelController {

    @Autowired
    private HotelService hotelService;

    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer minStar,
            @RequestParam(required = false) Double maxPrice) {

        List<Hotel> hotels = hotelService.searchWithAmap(keyword, cityId, minStar, maxPrice);
        return ResponseEntity.ok(hotels);
    }

    @GetMapping("/recommended")
    public ResponseEntity<?> recommended() {
        return ResponseEntity.ok(hotelService.getRecommendedFromAmap());
    }

    @GetMapping("/nearby")
    public ResponseEntity<?> nearby(
            @RequestParam double lng,
            @RequestParam double lat,
            @RequestParam(defaultValue = "3000") int radius) {
        return ResponseEntity.ok(hotelService.searchNearby(lng, lat, radius));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Hotel hotel = hotelService.getHotelById(id);
        if (hotel == null) {
            return ResponseEntity.ok(Map.of("success", false, "message", "酒店不存在"));
        }
        return ResponseEntity.ok(hotel);
    }
}

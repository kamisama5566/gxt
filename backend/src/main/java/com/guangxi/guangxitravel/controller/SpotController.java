package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Spot;
import com.guangxi.guangxitravel.service.SpotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/spots")
public class SpotController {
    
    @Autowired
    private SpotService spotService;
    
    @GetMapping
    public List<Spot> getSpots(@RequestParam(required = false) Long cityId) {
        if (cityId != null) {
            return spotService.getSpotsByCityId(cityId);
        }
        return spotService.getAllSpots();
    }
    
    @GetMapping("/explore")
    public List<Spot> getExploreSpots() {
        return spotService.getSpotsForExplore();
    }
    
    @GetMapping("/by-tags")
    public List<Spot> getSpotsByTags(@RequestParam List<String> tags) {
        return spotService.getSpotsByTags(tags);
    }
    
    @GetMapping("/tag-stats")
    public Map<String, Long> getTagStatistics() {
        return spotService.getTagStatistics();
    }
    
    @PostMapping
    public Spot addSpot(@RequestBody Spot spot) {
        return spotService.addSpot(spot);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSpot(@PathVariable Long id, @RequestBody Spot spot) {
        try {
            spot.setId(id);
            Spot updated = spotService.updateSpot(spot);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("error", "更新失败: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSpot(@PathVariable Long id) {
        try {
            spotService.deleteSpot(id);
            return ResponseEntity.ok(Map.of("message", "删除成功"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest()
                .body(Map.of("error", "删除失败: " + e.getMessage()));
        }
    }
}

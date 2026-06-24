package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.SpotWeatherRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendation")
public class WeatherRecommendationController {
    
    @Autowired
    private SpotWeatherRecommendationService recommendationService;
    
    @GetMapping("/spots")
    public List<Map<String, Object>> getWeatherBasedRecommendations() {
        System.out.println("接收到推荐请求，开始获取天气数据...");
        return recommendationService.getRecommendedSpots();
    }
}

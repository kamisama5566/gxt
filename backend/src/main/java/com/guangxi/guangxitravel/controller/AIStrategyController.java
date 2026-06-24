package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.AIStrategyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/strategy")
@CrossOrigin(origins = "*")
public class AIStrategyController {
    
    @Autowired
    private AIStrategyService aiStrategyService;
    
    @GetMapping("/generate")
    public Map<String, Object> generateStrategy(
            @RequestParam String spotName,
            @RequestParam String cityName) {
        return aiStrategyService.generateStrategy(spotName, cityName);
    }
}

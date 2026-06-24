package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {
    
    @Autowired
    private WeatherService weatherService;
    
    /**
     * 获取实时天气
     */
    @GetMapping("/current")
    public Map<String, Object> getCurrentWeather(@RequestParam(defaultValue = "南宁") String city) {
        return weatherService.getCurrentWeather(city);
    }
    
    /**
     * 获取天气预报
     */
    @GetMapping("/forecast")
    public Map<String, Object> getForecast(@RequestParam(defaultValue = "南宁") String city) {
        return weatherService.getWeatherForecast(city);
    }
}

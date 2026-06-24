package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Food;
import com.guangxi.guangxitravel.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    @Autowired
    private FoodService foodService;

    @GetMapping
    public List<Food> getFoods(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return foodService.searchFoods(keyword);
        }
        if (category != null && !category.isBlank()) {
            return foodService.getFoodsByCategory(category);
        }
        if (cityId != null) {
            return foodService.getFoodsByCityId(cityId);
        }
        return foodService.getAllFoods();
    }

    @GetMapping("/recommended")
    public List<Food> getRecommendedFoods() {
        return foodService.getRecommendedFoods();
    }

    @GetMapping("/{id}")
    public Food getFoodDetail(@PathVariable Long id) {
        return foodService.getFoodById(id);
    }
}

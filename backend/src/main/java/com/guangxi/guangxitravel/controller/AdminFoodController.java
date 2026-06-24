package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Food;
import com.guangxi.guangxitravel.service.FoodService;
import com.guangxi.guangxitravel.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/food")
@CrossOrigin(origins = "*")
public class AdminFoodController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private ImageService imageService;

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", foodService.getAllFoods()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Food food = foodService.getFoodById(id);
        if (food == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "美食不存在"));
        }
        return ResponseEntity.ok(Map.of("success", true, "data", food));
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Food food) {
        foodService.addFood(food);
        return ResponseEntity.ok(Map.of("success", true, "message", "添加成功"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Food food) {
        try {
            food.setId(id);
            foodService.updateFood(food);
            return ResponseEntity.ok(Map.of("success", true, "message", "更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            foodService.deleteFood(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/generate-image")
    public ResponseEntity<?> generateImage(@PathVariable Long id) {
        try {
            Food food = foodService.getFoodById(id);
            if (food == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "美食不存在"));
            }

            // Build a high-quality image prompt from food info
            String prompt = String.format(
                    "%s, famous local cuisine of Guangxi China, %s, professional food photography, appetizing presentation, warm lighting, restaurant style, ultra HD, 8K",
                    food.getName(),
                    food.getDescription() != null ? food.getDescription() : ""
            );

            String imageUrl = imageService.generateImage(prompt, 1024, 1024, "flux");

            // Update food record with the new image URL
            String existingImages = food.getImages();
            if (existingImages != null && !existingImages.isBlank()) {
                food.setImages(existingImages + "," + imageUrl);
            } else {
                food.setImages(imageUrl);
            }
            foodService.updateFood(food);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "图片生成成功",
                    "imageUrl", imageUrl
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("success", false, "message", "图片生成失败: " + e.getMessage()));
        }
    }

    @PostMapping("/generate-images-batch")
    public ResponseEntity<?> generateImagesBatch(
            @RequestParam(defaultValue = "true") boolean skipExisting,
            @RequestParam(defaultValue = "0") int limit) {

        List<Food> foods = foodService.getAllFoods();

        if (skipExisting) {
            foods = foods.stream()
                    .filter(f -> f.getImages() == null || f.getImages().isBlank())
                    .collect(Collectors.toList());
        }

        if (limit > 0) {
            foods = foods.stream().limit(limit).collect(Collectors.toList());
        }

        if (foods.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "所有美食已有图片，无需生成",
                    "total", 0
            ));
        }

        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> results = new ArrayList<>();

        for (Food food : foods) {
            try {
                String prompt = String.format(
                        "%s, famous local cuisine of Guangxi China, %s, professional food photography, appetizing presentation, warm lighting, restaurant style, ultra HD, 8K",
                        food.getName(),
                        food.getDescription() != null ? food.getDescription() : ""
                );

                String imageUrl = imageService.generateImage(prompt, 1024, 1024, "flux");

                String existingImages = food.getImages();
                if (existingImages != null && !existingImages.isBlank()) {
                    food.setImages(existingImages + "," + imageUrl);
                } else {
                    food.setImages(imageUrl);
                }
                foodService.updateFood(food);

                successCount++;
                results.add(Map.of("id", food.getId(), "name", food.getName(), "status", "ok", "url", imageUrl));
            } catch (Exception e) {
                failCount++;
                results.add(Map.of("id", food.getId(), "name", food.getName(), "status", "error", "error", e.getMessage()));
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "total", foods.size(),
                "successCount", successCount,
                "failCount", failCount,
                "results", results
        ));
    }
}

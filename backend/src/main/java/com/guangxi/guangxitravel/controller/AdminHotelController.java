package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.entity.Hotel;
import com.guangxi.guangxitravel.service.HotelService;
import com.guangxi.guangxitravel.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/hotel")
@CrossOrigin(origins = "*")
public class AdminHotelController {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private ImageService imageService;

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "data", hotelService.getAllHotels()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        Hotel hotel = hotelService.getHotelById(id);
        if (hotel == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "酒店不存在"));
        }
        return ResponseEntity.ok(Map.of("success", true, "data", hotel));
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Hotel hotel) {
        hotelService.addHotel(hotel);
        return ResponseEntity.ok(Map.of("success", true, "message", "添加成功"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Hotel hotel) {
        try {
            hotel.setId(id);
            hotelService.updateHotel(hotel);
            return ResponseEntity.ok(Map.of("success", true, "message", "更新成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            hotelService.deleteHotel(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{id}/generate-image")
    public ResponseEntity<?> generateImage(@PathVariable Long id) {
        try {
            Hotel hotel = hotelService.getHotelById(id);
            if (hotel == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "酒店不存在"));
            }

            String prompt = String.format(
                    "%s, luxury hotel in Guangxi China, %s, professional architectural photography, elegant interior, stunning exterior, warm lighting, ultra HD, 8K",
                    hotel.getName(),
                    hotel.getDescription() != null ? hotel.getDescription() : ""
            );

            String imageUrl = imageService.generateImage(prompt, 1024, 1024, "flux");

            String existingImages = hotel.getImages();
            if (existingImages != null && !existingImages.isBlank()) {
                hotel.setImages(existingImages + "," + imageUrl);
            } else {
                hotel.setImages(imageUrl);
            }
            hotelService.updateHotel(hotel);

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

        List<Hotel> hotels = hotelService.getAllHotels();

        if (skipExisting) {
            hotels = hotels.stream()
                    .filter(h -> h.getImages() == null || h.getImages().isBlank())
                    .collect(Collectors.toList());
        }

        if (limit > 0) {
            hotels = hotels.stream().limit(limit).collect(Collectors.toList());
        }

        if (hotels.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "所有酒店已有图片",
                    "total", 0
            ));
        }

        int successCount = 0;
        int failCount = 0;
        List<Map<String, Object>> results = new ArrayList<>();

        for (Hotel hotel : hotels) {
            try {
                String prompt = String.format(
                        "%s, luxury hotel in Guangxi China, %s, professional architectural photography, elegant interior, stunning exterior, warm lighting, ultra HD, 8K",
                        hotel.getName(),
                        hotel.getDescription() != null ? hotel.getDescription() : ""
                );

                String imageUrl = imageService.generateImage(prompt, 1024, 1024, "flux");

                String existingImages = hotel.getImages();
                if (existingImages != null && !existingImages.isBlank()) {
                    hotel.setImages(existingImages + "," + imageUrl);
                } else {
                    hotel.setImages(imageUrl);
                }
                hotelService.updateHotel(hotel);

                successCount++;
                results.add(Map.of("id", hotel.getId(), "name", hotel.getName(), "status", "ok", "url", imageUrl));
            } catch (Exception e) {
                failCount++;
                results.add(Map.of("id", hotel.getId(), "name", hotel.getName(), "status", "error", "error", e.getMessage()));
            }
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "total", hotels.size(),
                "successCount", successCount,
                "failCount", failCount,
                "results", results
        ));
    }
}

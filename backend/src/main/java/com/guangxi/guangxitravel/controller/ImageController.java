package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.FileUploadService;
import com.guangxi.guangxitravel.service.ImageCompositeService;
import com.guangxi.guangxitravel.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/image")
public class ImageController {

    @Autowired
    private ImageService imageService;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private ImageCompositeService compositeService;

    @PostMapping("/generate")
    public ResponseEntity<?> generateImage(@RequestBody Map<String, Object> body) {
        try {
            String prompt = (String) body.get("prompt");
            if (prompt == null || prompt.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "prompt不能为空"));
            }
            Integer width = body.containsKey("width") ? ((Number) body.get("width")).intValue() : null;
            Integer height = body.containsKey("height") ? ((Number) body.get("height")).intValue() : null;
            String model = (String) body.getOrDefault("model", null);

            String imageUrl = imageService.generateImage(prompt, width, height, model);
            return ResponseEntity.ok(Map.of("success", true, "imageUrl", imageUrl));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/spot")
    public ResponseEntity<?> generateSpotImage(@RequestBody Map<String, Object> body) {
        try {
            String spotName = (String) body.get("spotName");
            if (spotName == null || spotName.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "spotName不能为空"));
            }
            String description = (String) body.getOrDefault("description", "");
            String style = (String) body.getOrDefault("style", "photo");

            String imageUrl = imageService.generateSpotImage(spotName, description, style);
            return ResponseEntity.ok(Map.of("success", true, "imageUrl", imageUrl));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/route")
    public ResponseEntity<?> generateRouteImage(@RequestBody Map<String, Object> body) {
        try {
            String from = (String) body.get("from");
            String to = (String) body.get("to");
            if (from == null || from.isBlank() || to == null || to.isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "from和to不能为空"));
            }
            String waypoints = (String) body.getOrDefault("waypoints", "");
            String style = (String) body.getOrDefault("style", "map");

            String imageUrl = imageService.generateRouteImage(from, to, waypoints, style);
            return ResponseEntity.ok(Map.of("success", true, "imageUrl", imageUrl));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/styles")
    public ResponseEntity<?> getStyles() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "styles", Map.of(
                        "spot", new String[]{"photo", "illustration", "chinese", "watercolor", "poster", "sketch"},
                        "route", new String[]{"map", "illustration"}
                ),
                "description", Map.of(
                        "photo", "专业摄影风格，适合景点实景图",
                        "illustration", "数字插画风格，色彩鲜艳",
                        "chinese", "中国传统水墨画风格",
                        "watercolor", "水彩画风格",
                        "poster", "旅游海报设计风格",
                        "sketch", "手绘素描风格",
                        "map", "路线地图风格"
                )
        ));
    }

    /**
     * AI人物风景合成
     */
    @PostMapping("/composite")
    public ResponseEntity<?> compositePersonToScene(
            @RequestParam("personImage") MultipartFile personImage,
            @RequestParam("sceneImage") MultipartFile sceneImage,
            @RequestParam(value = "positionX", defaultValue = "0.5") double positionX,
            @RequestParam(value = "positionY", defaultValue = "0.5") double positionY,
            @RequestParam(value = "scale", defaultValue = "1.0") double scale,
            @RequestParam(value = "prompt", defaultValue = "") String prompt) {
        try {
            System.out.println("=== 收到人物风景合成请求 ===");

            if (personImage.isEmpty() || sceneImage.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "人物照和风景照不能为空"));
            }
            positionX = Math.max(0.0, Math.min(1.0, positionX));
            positionY = Math.max(0.0, Math.min(1.0, positionY));
            scale = Math.max(0.3, Math.min(2.0, scale));

            String personUrl = fileUploadService.uploadToOss(personImage);
            String sceneUrl = fileUploadService.uploadToOss(sceneImage);

            String compositeUrl = compositeService.compositePersonIntoScene(
                    personUrl, sceneUrl, positionX, positionY, scale, prompt);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "compositeUrl", compositeUrl,
                    "personUrl", personUrl,
                    "sceneUrl", sceneUrl
            ));

        } catch (Exception e) {
            System.err.println("人物风景合成失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "合成失败: " + e.getMessage()));
        }
    }
}

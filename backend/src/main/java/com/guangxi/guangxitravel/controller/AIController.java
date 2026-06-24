package com.guangxi.guangxitravel.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guangxi.guangxitravel.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIController {
    
    @Autowired
    private AIService aiService;

    @Autowired
    private com.guangxi.guangxitravel.service.FileUploadService fileUploadService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成景点攻略
     */
    @PostMapping("/strategy/spot")
    public ResponseEntity<?> generateSpotStrategy(
            @RequestParam String spotName,
            @RequestParam String cityName,
            @RequestParam(required = false) String description) {
        System.out.println("=== 收到AI攻略请求 ===");
        System.out.println("景点: " + spotName);
        System.out.println("城市: " + cityName);
        
        try {
            String strategy = aiService.generateSpotStrategy(spotName, cityName, description);
            
            // 如果AI返回失败，提供默认攻略
            if (strategy == null || strategy.isEmpty()) {
                System.out.println("AI返回空内容，使用默认攻略");
                return ResponseEntity.ok(getDefaultStrategy(spotName, cityName));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("strategy", strategy);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("AI攻略生成失败: " + e.getMessage());
            e.printStackTrace();
            // 返回默认攻略
            return ResponseEntity.ok(getDefaultStrategy(spotName, cityName));
        }
    }

    private Map<String, Object> getDefaultStrategy(String spotName, String cityName) {
        Map<String, Object> response = new HashMap<>();
        String defaultStrategy = String.format(
            "## %s 游玩攻略\n\n" +
            "**推荐游玩路线：**\n" +
            "1. 从入口进入，先游览主要景点区域\n" +
            "2. 沿着步道欣赏自然风光\n" +
            "3. 参观文化展示区了解当地历史\n" +
            "4. 在休息区放松休息\n\n" +
            "**注意事项：**\n" +
            "- 建议穿着舒适的运动鞋\n" +
            "- 携带防晒用品和饮用水\n" +
            "- 注意景区安全提示\n" +
            "- 保护环境，不乱扔垃圾\n\n" +
            "**特色体验：**\n" +
            "- 品尝当地特色美食\n" +
            "- 拍摄美丽风景照片\n" +
            "- 体验传统文化活动",
            spotName
        );
        response.put("strategy", defaultStrategy);
        return response;
    }
    
    /**
     * 生成美食推荐
     */
    @PostMapping("/recommendation/food")
    public Map<String, Object> generateFoodRecommendation(
            @RequestParam String cityName) {
        
        String recommendation = aiService.generateFoodRecommendation(cityName);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("recommendation", recommendation);
        return result;
    }
    
    /**
     * 生成住宿推荐
     */
    @PostMapping("/recommendation/hotel")
    public Map<String, Object> generateHotelRecommendation(
            @RequestParam String cityName) {
        
        String recommendation = aiService.generateHotelRecommendation(cityName);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("recommendation", recommendation);
        return result;
    }
    
    /**
     * 多轮对话
     */
    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, String>> messages = (List<Map<String, String>>) request.get("messages");

            if (messages == null || messages.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "消息列表不能为空"));
            }

            String content = aiService.chat(messages);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("content", content);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "对话失败: " + e.getMessage()));
        }
    }

    /**
     * 通用文本生成
     */
    @PostMapping("/generate")
    public Map<String, Object> generateText(
            @RequestBody Map<String, String> request) {

        String prompt = request.get("prompt");
        String result = aiService.generateText(prompt);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("content", result);
        return response;
    }

    /**
     * 定制行程方案
     */
    @PostMapping("/trip-plan")
    public ResponseEntity<?> generateTripPlan(@RequestBody Map<String, Object> request) {
        try {
            String destination = (String) request.get("destination");
            int days = request.get("days") != null ? ((Number) request.get("days")).intValue() : 3;
            String travelStyle = (String) request.getOrDefault("travelStyle", "自由行");
            String interests = request.get("interests") != null
                ? String.join("、", (java.util.List<String>) request.get("interests"))
                : "综合体验";
            String budget = (String) request.getOrDefault("budget", "舒适标准");

            if (destination == null || destination.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "目的地不能为空"));
            }

            String content = aiService.generateTripPlan(destination, days, travelStyle, interests, budget);
            return ResponseEntity.ok(Map.of("success", true, "content", content));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "行程生成失败: " + e.getMessage()));
        }
    }

    /**
     * 图片识别景点 + 自动生成攻略
     */
    @PostMapping("/identify-spot")
    public ResponseEntity<?> identifySpot(
            @RequestParam("image") MultipartFile image,
            @RequestParam(value = "contextPrompt", required = false) String contextPrompt) {
        try {
            // 快速校验
            if (image.isEmpty() || image.getSize() == 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "图片文件为空，请重新选择"));
            }
            System.out.println("=== 收到图片识别请求 ===");
            System.out.println("文件名: " + image.getOriginalFilename());

            // 1. 上传到 OSS
            String imageUrl = fileUploadService.uploadToOss(image);
            System.out.println("OSS上传完成");

            // 2. 调用 AI 识图
            String aiResponse = aiService.identifySpot(imageUrl, contextPrompt);
            System.out.println("AI识图完成");

            // 检测 AI 服务异常返回
            if (aiResponse == null || aiResponse.startsWith("AI") || aiResponse.startsWith("抱歉") || aiResponse.startsWith("图片地址无效")) {
                return ResponseEntity.ok(Map.of(
                    "success", false,
                    "error", aiResponse != null ? aiResponse : "AI服务异常"
                ));
            }

            // 3. 解析 AI 返回的 JSON
            String spotName;
            String cityName;
            String description;
            try {
                JsonNode json = extractJsonFromResponse(aiResponse);
                spotName = json.get("spotName").asText();
                cityName = json.get("cityName").asText();
                description = json.get("description").asText();
            } catch (Exception e) {
                System.out.println("JSON解析失败，使用兜底: " + e.getMessage());
                spotName = "未知景点";
                cityName = "广西";
                description = aiResponse;
            }

            // 4. 调用生成攻略（失败不影响识别结果）
            String strategy;
            try {
                strategy = aiService.generateSpotStrategy(spotName, cityName, description);
            } catch (Exception e) {
                System.out.println("攻略生成失败，返回识别结果: " + e.getMessage());
                strategy = null;
            }

            // 5. 返回完整结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("spotName", spotName);
            result.put("cityName", cityName);
            result.put("description", description);
            result.put("strategy", strategy);
            result.put("imageUrl", imageUrl);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            System.err.println("图片处理失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "图片处理失败: " + e.getMessage()));
        }
    }

    /**
     * 从 AI 返回中提取 JSON（兼容 markdown 代码块包裹）
     */
    private JsonNode extractJsonFromResponse(String text) throws Exception {
        if (text == null || text.isEmpty()) {
            throw new RuntimeException("AI 返回为空");
        }
        // 处理 markdown 代码块包裹: ```json ... ```
        String json = text.trim();
        if (json.contains("```json")) {
            int start = json.indexOf("```json") + 7;
            int end = json.indexOf("```", start);
            if (end > start) {
                json = json.substring(start, end).trim();
            }
        } else if (json.contains("```")) {
            int start = json.indexOf("```") + 3;
            int end = json.indexOf("```", start);
            if (end > start) {
                json = json.substring(start, end).trim();
            }
        }
        // 尝试找到第一个 { 到最后一个 }
        int braceStart = json.lastIndexOf('{');
        int braceEnd = json.lastIndexOf('}');
        if (braceStart >= 0 && braceEnd > braceStart) {
            json = json.substring(braceStart, braceEnd + 1);
        }
        return objectMapper.readTree(json);
    }
}

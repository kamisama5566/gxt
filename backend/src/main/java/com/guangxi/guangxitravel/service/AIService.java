package com.guangxi.guangxitravel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AIService {

    @Value("${dashscope.api.key}")
    private String apiKey;

    private static final String API_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
    private static final long CACHE_TTL_MS = 60 * 60 * 1000; // 1 小时

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // AI 响应缓存：key → {value, timestamp}
    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private static class CacheEntry {
        final String value;
        final long timestamp;
        CacheEntry(String value) { this.value = value; this.timestamp = System.currentTimeMillis(); }
        boolean isExpired() { return System.currentTimeMillis() - timestamp > CACHE_TTL_MS; }
    }

    private String getCachedOrCompute(String cacheKey, java.util.function.Supplier<String> computer) {
        CacheEntry entry = cache.get(cacheKey);
        if (entry != null && !entry.isExpired()) {
            System.out.println("AI缓存命中: " + cacheKey);
            return entry.value;
        }
        String result = computer.get();
        if (result != null && !result.isEmpty() && !result.startsWith("AI")) {
            cache.put(cacheKey, new CacheEntry(result));
            // 防止缓存无限增长，超过 500 条时清理过期项
            if (cache.size() > 500) {
                cache.entrySet().removeIf(e -> e.getValue().isExpired());
            }
        }
        return result;
    }
    
    public String generateText(String prompt) {
        try {
            System.out.println("=== AI请求开始 ===");
            System.out.println("Prompt: " + prompt.substring(0, Math.min(100, prompt.length())));
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-plus");
            
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            messages.add(message);
            requestBody.put("messages", messages);
            
            String jsonBody = objectMapper.writeValueAsString(requestBody);
            System.out.println("请求体: " + jsonBody);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("响应状态: " + response.statusCode());
            System.out.println("响应体: " + response.body());
            
            JsonNode jsonNode = objectMapper.readTree(response.body());
            
            if (jsonNode.has("choices")) {
                JsonNode choices = jsonNode.get("choices");
                if (choices != null && choices.size() > 0) {
                    String content = choices.get(0).get("message").get("content").asText();
                    System.out.println("AI生成成功");
                    return content;
                }
            }
            
            if (jsonNode.has("error")) {
                System.err.println("AI错误: " + jsonNode.get("error"));
            }
            
            return "AI生成失败";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI服务暂时不可用";
        }
    }
    
    /**
     * 多轮对话
     */
    public String chat(List<Map<String, String>> messages) {
        try {
            System.out.println("=== AI对话请求 ===");

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-plus");

            // 添加系统提示词
            List<Map<String, String>> allMessages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", "你是一位专业的广西旅游助手，名叫'桂小游'。你熟悉广西各大城市（桂林、南宁、北海、柳州、崇左、百色、梧州、钦州、防城港、贵港、玉林、来宾、贺州、河池）的景点、美食、住宿和交通信息。请用热情友好的语气回答用户问题，提供实用、准确的旅游建议。回答时使用Markdown格式，用标题、列表等让信息更清晰。回答控制在500字以内。");
            allMessages.add(systemMsg);
            allMessages.addAll(messages);
            requestBody.put("messages", allMessages);

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("响应状态: " + response.statusCode());

            JsonNode jsonNode = objectMapper.readTree(response.body());

            if (jsonNode.has("choices")) {
                JsonNode choices = jsonNode.get("choices");
                if (choices != null && choices.size() > 0) {
                    String content = choices.get(0).get("message").get("content").asText();
                    System.out.println("AI回复成功");
                    return content;
                }
            }

            if (jsonNode.has("error")) {
                System.err.println("AI错误: " + jsonNode.get("error"));
            }

            return "抱歉，我暂时无法回答这个问题，请稍后再试。";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI服务暂时不可用，请稍后再试。";
        }
    }

    /**
     * 生成景点攻略
     */
    public String generateSpotStrategy(String spotName, String cityName, String description) {
        String cacheKey = "strategy:spot:" + cityName + ":" + spotName;
        return getCachedOrCompute(cacheKey, () -> {
            String prompt = String.format(
                    "你是一位专业的旅游规划师，请为以下景点生成详细的旅游攻略：\n\n" +
                    "景点名称：%s\n" +
                    "所在城市：%s\n" +
                    "景点介绍：%s\n\n" +
                    "请按以下格式输出：\n" +
                    "1. 最佳游览时间建议\n" +
                    "2. 推荐游览路线\n" +
                    "3. 注意事项\n" +
                    "4. 特色体验推荐\n\n" +
                    "要求：内容详实、实用，字数控制在500字以内。",
                    spotName, cityName, description
            );
            return generateText(prompt);
        });
    }
    
    /**
     * 生成美食推荐
     */
    public String generateFoodRecommendation(String cityName) {
        String cacheKey = "recommendation:food:" + cityName;
        return getCachedOrCompute(cacheKey, () -> {
            String prompt = String.format(
                    "你是一位美食专家，请推荐%s的必吃美食：\n\n" +
                    "要求：\n" +
                    "1. 推荐3-5道当地特色美食\n" +
                    "2. 每道菜包含：菜名、特色介绍、推荐理由\n" +
                    "3. 字数控制在300字以内",
                    cityName
            );
            return generateText(prompt);
        });
    }

    /**
     * 生成住宿推荐
     */
    public String generateHotelRecommendation(String cityName) {
        String cacheKey = "recommendation:hotel:" + cityName;
        return getCachedOrCompute(cacheKey, () -> {
            String prompt = String.format(
                    "你是一位旅游住宿专家，请推荐%s的优质住宿：\n\n" +
                    "要求：\n" +
                    "1. 推荐3-5家不同档次的酒店/民宿\n" +
                    "2. 每家包含：名称、特色、适合人群\n" +
                    "3. 字数控制在300字以内",
                    cityName
            );
            return generateText(prompt);
        });
    }

    /**
     * 生成定制行程方案
     */
    public String generateTripPlan(String destination, int days, String travelStyle,
                                   String interests, String budget) {
        String cacheKey = String.format("tripPlan:%s:%d:%s:%s:%s",
                destination, days, travelStyle, interests, budget);
        return getCachedOrCompute(cacheKey, () -> {
            String prompt = String.format(
            "你是一位资深的广西旅游规划专家，请为用户定制一份详细的%s行程方案。\n\n" +
            "## 用户需求\n" +
            "- 目的地：%s\n" +
            "- 行程天数：%d天\n" +
            "- 出行方式：%s\n" +
            "- 兴趣偏好：%s\n" +
            "- 预算范围：%s\n\n" +
            "## 输出要求\n" +
            "请按以下Markdown格式输出完整的行程方案：\n\n" +
            "### 行程概览\n" +
            "用一段话简要概括这趟旅行的特色和亮点（2-3句）。\n\n" +
            "### Day 1：主题标题\n" +
            "- **上午（建议时间）**：景点/活动名称 - 简要描述和游玩建议\n" +
            "- **中午（建议时间）**：推荐午餐地点和特色美食\n" +
            "- **下午（建议时间）**：景点/活动名称 - 简要描述和游玩建议\n" +
            "- **晚上（建议时间）**：晚餐推荐 + 夜间活动或住宿建议\n" +
            "- 交通提示：当天的交通方式建议\n\n" +
            "（每天按此格式，共%d天）\n\n" +
            "### 预算参考\n" +
            "按%s标准，给出大致的费用估算（门票、餐饮、住宿、交通分别估算）。\n\n" +
            "### 实用贴士\n" +
            "- 3-5条实用旅行建议（天气、穿着、预订、注意事项等）\n\n" +
            "要求：内容详实具体，给出真实的景点名、餐厅名、酒店名，时间安排合理，控制在1000字以内。",
            destination, destination, days, travelStyle, interests,
            budget, days, budget
        );

            return generateText(prompt);
        });
    }

    private static final String DEFAULT_IDENTIFY_PROMPT =
        "请识别这张图片中的旅游景点。如果你能确定具体景点，请以JSON格式返回：" +
        "{\"spotName\":\"景点名称\",\"cityName\":\"所在城市\",\"description\":\"50字以内的简要介绍\"}。" +
        "如果你不确定，请根据画面特征（山水、建筑风格、地貌等）推测最可能的广西景点。";

    /**
     * 识别图片中的旅游景点（多模态）
     */
    public String identifySpot(String imageUrl, String contextPrompt) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return "图片地址无效，请重新上传图片。";
        }
        try {
            System.out.println("=== AI识图开始 ===");

            // 构建 content 数组：[image_url, text]
            List<Map<String, Object>> content = new ArrayList<>();

            Map<String, Object> imagePart = new HashMap<>();
            imagePart.put("type", "image_url");
            Map<String, String> imageUrlObj = new HashMap<>();
            imageUrlObj.put("url", imageUrl);
            imagePart.put("image_url", imageUrlObj);
            content.add(imagePart);

            Map<String, Object> textPart = new HashMap<>();
            textPart.put("type", "text");
            textPart.put("text", contextPrompt != null && !contextPrompt.isEmpty()
                ? contextPrompt : DEFAULT_IDENTIFY_PROMPT);
            content.add(textPart);

            // 构建消息
            Map<String, Object> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", content);

            List<Map<String, Object>> messages = new ArrayList<>();
            messages.add(userMessage);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-vl-plus");
            requestBody.put("messages", messages);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            System.out.println("识图请求体长度: " + jsonBody.length());

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(30))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("识图响应状态: " + response.statusCode());
            System.out.println("识图响应体: " + response.body());

            JsonNode jsonNode = objectMapper.readTree(response.body());

            if (jsonNode.has("choices")) {
                JsonNode choices = jsonNode.get("choices");
                if (choices != null && choices.size() > 0) {
                    String contentText = choices.get(0).get("message").get("content").asText();
                    System.out.println("AI识图成功");
                    return contentText;
                }
            }

            if (jsonNode.has("error")) {
                System.err.println("识图错误: " + jsonNode.get("error"));
            }

            return "抱歉，无法识别这张图片中的景点，请尝试换一张清晰的照片。";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI识图服务暂时不可用，请稍后再试。";
        }
    }
}

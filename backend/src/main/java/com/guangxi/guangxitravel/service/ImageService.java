package com.guangxi.guangxitravel.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ImageService {

    @Value("${pollinations.model:flux}")
    private String defaultModel;

    @Value("${pollinations.width:1024}")
    private int defaultWidth;

    @Value("${pollinations.height:1024}")
    private int defaultHeight;

    @Autowired
    private FileUploadService fileUploadService;

    private static final String POLLINATIONS_BASE = "https://image.pollinations.ai/prompt/";
    private static final long CACHE_TTL_MS = 24 * 60 * 60 * 1000;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ConcurrentHashMap<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private static class CacheEntry {
        final String url;
        final long timestamp;
        CacheEntry(String url) {
            this.url = url;
            this.timestamp = System.currentTimeMillis();
        }
        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > CACHE_TTL_MS;
        }
    }

    public String generateImage(String prompt, Integer width, Integer height, String model) {
        String enhancedPrompt = enhanceGeneralPrompt(prompt);
        return generateFromPollinations(enhancedPrompt, width, height, model);
    }

    public String generateSpotImage(String spotName, String description, String style) {
        String prompt = buildSpotPrompt(spotName, description, style);
        return generateFromPollinations(prompt, defaultWidth, defaultHeight, defaultModel);
    }

    public String generateRouteImage(String from, String to, String waypoints, String style) {
        String prompt = buildRoutePrompt(from, to, waypoints, style);
        return generateFromPollinations(prompt, 1200, 800, defaultModel);
    }

    private String generateFromPollinations(String prompt, Integer width, Integer height, String model) {
        int w = width != null ? width : defaultWidth;
        int h = height != null ? height : defaultHeight;
        String m = model != null ? model : defaultModel;

        String cacheKey = prompt + "|" + w + "|" + h + "|" + m;
        CacheEntry entry = cache.get(cacheKey);
        if (entry != null && !entry.isExpired()) {
            System.out.println("图片缓存命中: " + cacheKey.substring(0, Math.min(80, cacheKey.length())));
            return entry.url;
        }

        try {
            String encodedPrompt = URLEncoder.encode(prompt, StandardCharsets.UTF_8);
            String url = String.format("%s%s?width=%d&height=%d&model=%s&nologo=true&seed=%d",
                    POLLINATIONS_BASE, encodedPrompt, w, h, m,
                    (int) (Math.random() * 1000000));

            System.out.println("图片生成请求: " + prompt.substring(0, Math.min(80, prompt.length())));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(120))
                    .GET()
                    .build();

            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());

            if (response.statusCode() == 200 && response.body() != null && response.body().length > 1000) {
                String fileName = "image_" + UUID.randomUUID().toString().substring(0, 8) + ".jpg";
                String ossUrl = fileUploadService.uploadBytesToOss(response.body(), fileName);
                cache.put(cacheKey, new CacheEntry(ossUrl));
                if (cache.size() > 200) {
                    cache.entrySet().removeIf(e -> e.getValue().isExpired());
                }
                System.out.println("图片生成成功: " + ossUrl);
                return ossUrl;
            } else {
                String msg = "图片生成返回异常，状态码:" + response.statusCode()
                        + "，大小:" + (response.body() != null ? response.body().length : 0);
                System.err.println(msg);
                throw new RuntimeException(msg);
            }
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new RuntimeException("图片生成失败: " + e.getMessage());
        }
    }

    private String enhanceGeneralPrompt(String prompt) {
        boolean hasChinese = prompt.codePoints().anyMatch(c -> c > 0x4E00 && c < 0x9FFF);
        if (hasChinese) {
            prompt = prompt + ", high quality, detailed, professional photography, 4K, stunning";
        }
        return prompt;
    }

    private String buildSpotPrompt(String spotName, String description, String style) {
        String styleDesc;
        if (style == null) {
            styleDesc = "professional travel photography, golden hour lighting, ultra HD, 8K";
        } else {
            styleDesc = switch (style.toLowerCase()) {
                case "illustration" -> "beautiful digital illustration, artistic style, vibrant";
                case "chinese" -> "traditional Chinese ink wash painting style, guohua, elegant brushwork";
                case "watercolor" -> "soft watercolor painting style, artistic travel illustration";
                case "poster" -> "modern travel poster design, bold colors, typographic layout";
                case "sketch" -> "detailed pencil sketch, hand-drawn architectural illustration";
                default -> "professional travel photography, golden hour lighting, ultra HD, 8K";
            };
        }
        return String.format(
                "Beautiful scenery of %s, Guangxi China, %s, %s, travel magazine quality",
                spotName,
                description != null && !description.isEmpty() ? description : "famous tourist attraction",
                styleDesc);
    }

    private String buildRoutePrompt(String from, String to, String waypoints, String style) {
        String waypointsStr = waypoints != null && !waypoints.isEmpty()
                ? ", passing through " + waypoints : "";
        return String.format(
                "Illustrated travel route map from %s to %s%s in Guangxi China, scenic tourist route with landmarks marked along the way, clean minimalist cartography style, warm earthy colors, travel brochure design, Chinese landscape elements, mountains and rivers",
                from, to, waypointsStr);
    }
}

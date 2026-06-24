package com.guangxi.guangxitravel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Service
public class WeatherService {
    
    @Value("${qweather.api.key}")
    private String apiKey;
    
    // 你的专属 API 域名
    private static final String API_BASE_URL = "https://ph2tuq6xud.re.qweatherapi.com";
    
    // 使用 Java 原生 HttpClient
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 1. 补全 Map 定义，使用 Long 键匹配数据库
    private static final Map<Long, String> CITY_WEATHER_ID_MAP = new HashMap<>();
    static {
        CITY_WEATHER_ID_MAP.put(1L, "101300101");
        CITY_WEATHER_ID_MAP.put(2L, "101300301");
        CITY_WEATHER_ID_MAP.put(3L, "101300501");
        CITY_WEATHER_ID_MAP.put(4L, "101300601");
        CITY_WEATHER_ID_MAP.put(5L, "101300701");
        CITY_WEATHER_ID_MAP.put(6L, "101301401");
        CITY_WEATHER_ID_MAP.put(7L, "101300401");
        CITY_WEATHER_ID_MAP.put(8L, "101300801");
        CITY_WEATHER_ID_MAP.put(9L, "101300901");
        CITY_WEATHER_ID_MAP.put(10L, "101301001");
        CITY_WEATHER_ID_MAP.put(11L, "101300801");
        CITY_WEATHER_ID_MAP.put(12L, "101301101");
        CITY_WEATHER_ID_MAP.put(13L, "101301201");
        CITY_WEATHER_ID_MAP.put(14L, "101301301");
        CITY_WEATHER_ID_MAP.put(15L, "101301301");
        CITY_WEATHER_ID_MAP.put(17L, "101300801");
    }

    // 2. 补全城市名到 ID 的映射（用于按名称查询）
    private static final Map<String, String> CITY_NAME_TO_ID_MAP = new HashMap<>();
    static {
        CITY_NAME_TO_ID_MAP.put("南宁", "101300101");
        CITY_NAME_TO_ID_MAP.put("柳州", "101300301");
        CITY_NAME_TO_ID_MAP.put("桂林", "101300501");
        CITY_NAME_TO_ID_MAP.put("梧州", "101300601");
        CITY_NAME_TO_ID_MAP.put("北海", "101300701");
        CITY_NAME_TO_ID_MAP.put("贵港", "101300801");
        CITY_NAME_TO_ID_MAP.put("贺州", "101300801");
        CITY_NAME_TO_ID_MAP.put("玉林", "101300901");
        CITY_NAME_TO_ID_MAP.put("百色", "101301001");
        CITY_NAME_TO_ID_MAP.put("河池", "101301101");
        CITY_NAME_TO_ID_MAP.put("来宾", "101301201");
        CITY_NAME_TO_ID_MAP.put("崇左", "101301301");
        CITY_NAME_TO_ID_MAP.put("防城港", "101301401");
    }

    public Map<String, Object> getCurrentWeather(String cityName) {
        try {
            String cityId = CITY_NAME_TO_ID_MAP.getOrDefault(cityName, "101300101");
            String url = String.format("%s/v7/weather/now?location=%s&key=%s", API_BASE_URL, cityId, apiKey);
            String json = sendRequest(url);
            if (json == null) return null;
            
            JsonNode rootNode = objectMapper.readTree(json);
            if ("200".equals(rootNode.get("code").asText())) {
                JsonNode now = rootNode.get("now");
                Map<String, Object> weather = new HashMap<>();
                weather.put("city", cityName);
                weather.put("temperature", now.get("temp").asInt());
                weather.put("feelsLike", now.get("feelsLike").asInt());
                weather.put("weather", now.get("text").asText());
                weather.put("windDir", now.get("windDir").asText());
                weather.put("windScale", now.get("windScale").asText());
                weather.put("humidity", now.get("humidity").asInt());
                weather.put("visibility", now.get("vis").asText());
                weather.put("updateTime", now.get("obsTime").asText());
                return weather;
            }
        } catch (Exception e) {
            System.err.println("获取实时天气失败: " + e.getMessage());
        }
        return null;
    }
    
    public Map<String, Object> getWeatherForecast(String cityName) {
        try {
            String cityId = CITY_NAME_TO_ID_MAP.getOrDefault(cityName, "101300101");
            String url = String.format("%s/v7/weather/7d?location=%s&key=%s", API_BASE_URL, cityId, apiKey);
            String json = sendRequest(url);
            if (json == null) return null;
            
            JsonNode rootNode = objectMapper.readTree(json);
            if ("200".equals(rootNode.get("code").asText())) {
                return parseDailyForecast(rootNode, cityName);
            }
        } catch (Exception e) {
            System.err.println("获取天气预报失败: " + e.getMessage());
        }
        return null;
    }
    
    public Map<String, Object> getWeatherByCityId(String cityId) {
        try {
            String url = String.format("%s/v7/weather/7d?location=%s&key=%s", API_BASE_URL, cityId, apiKey);
            String json = sendRequest(url);
            if (json == null) return null;
            
            JsonNode rootNode = objectMapper.readTree(json);
            if ("200".equals(rootNode.get("code").asText())) {
                return parseDailyForecast(rootNode, null);
            }
        } catch (Exception e) {
            System.err.println("获取景点天气失败: " + e.getMessage());
        }
        return null;
    }
    
    // 3. 终极解压逻辑：尝试 GZIP，失败则当作文本
    private String sendRequest(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();
            
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            
            if (response.statusCode() != 200) {
                System.err.println("API 请求失败，状态码: " + response.statusCode());
                return null;
            }
            
            byte[] rawBytes = response.body();
            if (rawBytes == null || rawBytes.length == 0) return null;
            
            // 强制尝试 GZIP 解压
            try (java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(rawBytes);
                 java.util.zip.GZIPInputStream gis = new java.util.zip.GZIPInputStream(bais)) {
                
                byte[] decompressed = gis.readAllBytes();
                String json = new String(decompressed, java.nio.charset.StandardCharsets.UTF_8);
                System.out.println("GZIP 解压成功，长度: " + json.length());
                return json;
            } catch (java.util.zip.ZipException e) {
                // 如果不是 GZIP，尝试当作文本处理
                System.out.println("非 GZIP 格式，尝试直接解析文本...");
                return new String(rawBytes, java.nio.charset.StandardCharsets.UTF_8);
            }
            
        } catch (Exception e) {
            System.err.println("请求异常: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    private Map<String, Object> parseDailyForecast(JsonNode rootNode, String cityName) {
        JsonNode daily = rootNode.get("daily");
        List<Map<String, Object>> forecastList = new ArrayList<>();
        
        if (daily != null) {
            for (JsonNode day : daily) {
                Map<String, Object> dayWeather = new HashMap<>();
                dayWeather.put("date", day.get("fxDate").asText());
                dayWeather.put("tempMax", day.get("tempMax").asInt());
                dayWeather.put("tempMin", day.get("tempMin").asInt());
                dayWeather.put("weatherDay", day.get("textDay").asText());
                dayWeather.put("weatherNight", day.get("textNight").asText());
                dayWeather.put("humidity", day.get("humidity").asInt());
                dayWeather.put("rainfall", day.has("precip") ? day.get("precip").asDouble() : 0.0);
                dayWeather.put("uvIndex", day.has("uvIndex") ? day.get("uvIndex").asInt() : 0);
                forecastList.add(dayWeather);
            }
        }
        
        Map<String, Object> forecast = new HashMap<>();
        if (cityName != null) forecast.put("city", cityName);
        forecast.put("daily", forecastList);
        return forecast;
    }
}

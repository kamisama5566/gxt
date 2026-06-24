package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.Spot;
import com.guangxi.guangxitravel.mapper.SpotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class SpotWeatherRecommendationService {
    
    @Autowired
    private SpotMapper spotMapper;
    
    @Autowired
    private WeatherService weatherService;
    
    // 添加缓存机制 - 缓存推荐结果
    private List<Map<String, Object>> cachedRecommendations = null;
    private long lastCacheTime = 0;
    private static final long CACHE_DURATION = 30 * 60 * 1000; // 30分钟缓存
    
    private static final Map<Long, String> CITY_ID_MAP = new HashMap<>();
    static {
        CITY_ID_MAP.put(1L, "南宁");
        CITY_ID_MAP.put(2L, "柳州");
        CITY_ID_MAP.put(3L, "桂林");
        CITY_ID_MAP.put(4L, "梧州");
        CITY_ID_MAP.put(5L, "北海");
        CITY_ID_MAP.put(6L, "防城港");
        CITY_ID_MAP.put(7L, "钦州");
        CITY_ID_MAP.put(8L, "贵港");
        CITY_ID_MAP.put(9L, "玉林");
        CITY_ID_MAP.put(10L, "百色");
        CITY_ID_MAP.put(11L, "贺州");
        CITY_ID_MAP.put(12L, "河池");
        CITY_ID_MAP.put(13L, "来宾");
        CITY_ID_MAP.put(14L, "崇左");
    }
    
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
    
    public List<Map<String, Object>> getRecommendedSpots() {
        // 检查缓存是否有效
        long now = System.currentTimeMillis();
        if (cachedRecommendations != null && (now - lastCacheTime) < CACHE_DURATION) {
            System.out.println("使用缓存的推荐数据，距离上次更新: " + (now - lastCacheTime) / 1000 + "秒");
            return cachedRecommendations;
        }
        
        System.out.println("缓存已过期或不存在，重新获取推荐数据...");
        
        System.out.println("========== 开始调试 ==========");
        System.out.println("CITY_WEATHER_ID_MAP 内容:");
        System.out.println("键 1: " + CITY_WEATHER_ID_MAP.get(1));
        System.out.println("键 2: " + CITY_WEATHER_ID_MAP.get(2));
        System.out.println("键 3: " + CITY_WEATHER_ID_MAP.get(3));
        System.out.println("键 7: " + CITY_WEATHER_ID_MAP.get(7));
        System.out.println("键 15: " + CITY_WEATHER_ID_MAP.get(15));
        System.out.println("键 17: " + CITY_WEATHER_ID_MAP.get(17));
        System.out.println("Map 大小: " + CITY_WEATHER_ID_MAP.size());
        System.out.println("==============================");
        
        System.out.println("开始获取所有景点...");
        List<Spot> allSpots = spotMapper.findAll();
        System.out.println("获取到 " + allSpots.size() + " 个景点");
        
        if (!allSpots.isEmpty()) {
            Spot firstSpot = allSpots.get(0);
            System.out.println("第一个景点: " + firstSpot.getName());
            System.out.println("城市ID类型: " + firstSpot.getCityId().getClass().getName());
            System.out.println("城市ID值: " + firstSpot.getCityId());
            System.out.println("尝试获取映射: " + CITY_WEATHER_ID_MAP.get(firstSpot.getCityId()));
        }
        
        List<Map<String, Object>> scoredSpots = new ArrayList<>();
        
        for (Spot spot : allSpots) {
            try {
                System.out.println("处理景点: " + spot.getName() + ", cityId=" + spot.getCityId() + ", cityId类型=" + spot.getCityId().getClass().getSimpleName());
                
                String weatherCityId = CITY_WEATHER_ID_MAP.get(spot.getCityId());
                if (weatherCityId == null) {
                    System.out.println("  -> 景点 " + spot.getName() + " 的城市ID " + spot.getCityId() + " 没有映射");
                    continue;
                }
                
                System.out.println("  -> 正在获取 " + spot.getName() + " (" + CITY_ID_MAP.get(spot.getCityId()) + ") 的天气预报...");
                Map<String, Object> forecast = weatherService.getWeatherByCityId(weatherCityId);
                
                List<Map<String, Object>> daily = new ArrayList<>();
                if (forecast != null) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> forecastDaily = (List<Map<String, Object>>) forecast.get("daily");
                    if (forecastDaily != null) {
                        daily = forecastDaily;
                    }
                } else {
                    System.out.println("  -> 获取 " + spot.getName() + " 天气预报失败，使用默认数据");
                    daily = getDefaultWeatherData();
                }
                
                double score = calculateWeatherScore(daily, spot.getTags());
                
                Map<String, Object> spotData = new HashMap<>();
                spotData.put("id", spot.getId());
                spotData.put("name", spot.getName());
                spotData.put("cityId", spot.getCityId());
                spotData.put("cityName", CITY_ID_MAP.get(spot.getCityId()));
                spotData.put("description", spot.getDescription());
                spotData.put("images", spot.getImages());
                spotData.put("tags", spot.getTags());
                spotData.put("score", Math.round(score * 10) / 10.0);
                spotData.put("recommendReason", getRecommendReason(daily));
                spotData.put("weekForecast", daily);
                
                scoredSpots.add(spotData);
                
            } catch (Exception e) {
                System.err.println("处理景点 " + spot.getName() + " 天气数据失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("推荐景点数量: " + scoredSpots.size());
        
        // 排序并缓存结果
        List<Map<String, Object>> result = scoredSpots.stream()
            .sorted((a, b) -> Double.compare((double)b.get("score"), (double)a.get("score")))
            .limit(10)
            .collect(Collectors.toList());
        
        cachedRecommendations = result;
        lastCacheTime = now;
        System.out.println("推荐数据已缓存，缓存时间: " + new Date(lastCacheTime));
        
        return result;
    }
    
    private List<Map<String, Object>> getDefaultWeatherData() {
        List<Map<String, Object>> defaultDays = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            Map<String, Object> day = new HashMap<>();
            day.put("date", "");
            day.put("tempMax", 25);
            day.put("tempMin", 18);
            day.put("weatherDay", "晴");
            day.put("weatherNight", "晴");
            day.put("humidity", 60);
            day.put("rainfall", 0.0);
            day.put("uvIndex", 5);
            defaultDays.add(day);
        }
        return defaultDays;
    }

    private double calculateWeatherScore(List<Map<String, Object>> daily, String tagsJson) {
        double totalScore = 0;
        int validDays = 0;
        
        List<String> tags = parseTags(tagsJson);
        
        for (Map<String, Object> day : daily) {
            double dayScore = 0;
            
            Integer tempMax = (Integer) day.get("tempMax");
            Integer tempMin = (Integer) day.get("tempMin");
            String weatherDay = (String) day.get("weatherDay");
            Double rainfall = (Double) day.get("rainfall");
            Integer humidity = (Integer) day.get("humidity");
            
            if (tempMax == null || tempMin == null) continue;
            
            double avgTemp = (tempMax + tempMin) / 2.0;
            
            if (avgTemp >= 18 && avgTemp <= 28) {
                dayScore += 30;
            } else if (avgTemp >= 15 && avgTemp <= 30) {
                dayScore += 20;
            } else if (avgTemp >= 10 && avgTemp <= 33) {
                dayScore += 10;
            }
            
            if (rainfall != null && rainfall < 5) {
                dayScore += 25;
            } else if (rainfall != null && rainfall < 15) {
                dayScore += 15;
            } else if (rainfall != null) {
                dayScore += 5;
            }
            
            if (weatherDay != null && !weatherDay.contains("雨") && !weatherDay.contains("雪")) {
                dayScore += 20;
            } else if (weatherDay != null && weatherDay.contains("多云")) {
                dayScore += 15;
            }
            
            if (humidity != null && humidity >= 40 && humidity <= 70) {
                dayScore += 15;
            } else if (humidity != null) {
                dayScore += 8;
            }
            
            if (tags.contains("海滩") || tags.contains("海岛")) {
                if (weatherDay != null && weatherDay.contains("晴")) {
                    dayScore += 10;
                }
                if (avgTemp >= 25) {
                    dayScore += 10;
                }
            }
            
            if (tags.contains("避暑") || tags.contains("瀑布")) {
                if (avgTemp <= 25) {
                    dayScore += 10;
                }
            }
            
            totalScore += dayScore;
            validDays++;
        }
        
        return validDays > 0 ? totalScore / validDays : 0;
    }
    
    private List<String> parseTags(String tagsJson) {
        List<String> tags = new ArrayList<>();
        if (tagsJson == null || tagsJson.isEmpty()) return tags;
        
        try {
            tagsJson = tagsJson.replace("[", "").replace("]", "").replace("\"", "");
            String[] tagArray = tagsJson.split(",");
            for (String tag : tagArray) {
                tag = tag.trim();
                if (!tag.isEmpty()) {
                    tags.add(tag);
                }
            }
        } catch (Exception e) {
            System.err.println("解析标签失败: " + e.getMessage());
        }
        
        return tags;
    }
    
    private String getRecommendReason(List<Map<String, Object>> daily) {
        if (daily == null || daily.isEmpty()) return "综合推荐";
        
        Map<String, Object> firstDay = daily.get(0);
        Integer tempMax = (Integer) firstDay.get("tempMax");
        Integer tempMin = (Integer) firstDay.get("tempMin");
        String weather = (String) firstDay.get("weatherDay");
        Double rainfall = (Double) firstDay.get("rainfall");
        
        if (tempMax != null && tempMin != null) {
            double avgTemp = (tempMax + tempMin) / 2.0;
            if (avgTemp >= 20 && avgTemp <= 26) {
                return "温度舒适";
            }
        }
        
        if (rainfall != null && rainfall < 5) {
            return "天气晴好";
        }
        
        if (weather != null && weather.contains("晴")) {
            return "晴朗天气";
        }
        
        return "适宜出游";
    }
}

package com.guangxi.guangxitravel.controller;

import com.guangxi.guangxitravel.service.AmapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/map")
@CrossOrigin(origins = "*")
public class AmapController {
    
    @Autowired
    private AmapService amapService;
    
    @GetMapping("/geocode")
    public ResponseEntity<?> getCoordinate(
            @RequestParam String address,
            @RequestParam String city) {
        System.out.println("=== 地理编码请求 ===");
        System.out.println("地址: " + address);
        System.out.println("城市: " + city);
        
        try {
            Map<String, Object> result = amapService.getCoordinate(address, city);
            if (result != null) {
                System.out.println("坐标获取成功: " + result);
                return ResponseEntity.ok(result);
            } else {
                System.out.println("坐标获取失败，返回默认坐标");
                return ResponseEntity.ok(getDefaultCoordinate(city));
            }
        } catch (Exception e) {
            System.err.println("地理编码失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(getDefaultCoordinate(city));
        }
    }
    
    @GetMapping("/nearby/food")
    public ResponseEntity<?> searchNearbyFood(
            @RequestParam String location,
            @RequestParam(defaultValue = "3000") int radius) {
        System.out.println("=== 搜索附近美食 ===");
        System.out.println("位置: " + location);
        System.out.println("半径: " + radius);
        
        try {
            List<Map<String, Object>> results = amapService.searchNearbyFood(location, radius);
            System.out.println("找到美食数量: " + results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            System.err.println("搜索美食失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    @GetMapping("/nearby/hotel")
    public ResponseEntity<?> searchNearbyHotel(
            @RequestParam String location,
            @RequestParam(defaultValue = "3000") int radius) {
        System.out.println("=== 搜索附近酒店 ===");
        System.out.println("位置: " + location);
        System.out.println("半径: " + radius);
        
        try {
            List<Map<String, Object>> results = amapService.searchNearbyHotel(location, radius);
            System.out.println("找到酒店数量: " + results.size());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            System.err.println("搜索酒店失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(new ArrayList<>());
        }
    }
    
    @Value("${amap.api.key}")
    private String amapKey;

    @GetMapping("/ip-location")
    public ResponseEntity<?> ipLocation() {
        try {
            String url = "https://restapi.amap.com/v3/ip?key=" + amapKey;
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(url))
                    .GET()
                    .build();
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpResponse<String> response = client.send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode node = mapper.readTree(response.body());

            String rect = node.has("rectangle") ? node.get("rectangle").asText() : "";
            if (!rect.isBlank()) {
                String[] parts = rect.split(";")[0].split(",");
                return ResponseEntity.ok(Map.of(
                        "longitude", Double.parseDouble(parts[0]),
                        "latitude", Double.parseDouble(parts[1]),
                        "city", node.has("city") ? node.get("city").asText() : "",
                        "province", node.has("province") ? node.get("province").asText() : ""
                ));
            }
            return ResponseEntity.ok(Map.of("success", false, "message", "IP定位失败"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }

    private Map<String, Object> getDefaultCoordinate(String city) {
        Map<String, Object> defaultCoord = new HashMap<>();
        Map<String, String> cityCoords = new HashMap<>();
        cityCoords.put("桂林", "110.290389,25.274214");
        cityCoords.put("阳朔", "110.493442,24.775311");
        cityCoords.put("南宁", "108.366543,22.817002");
        cityCoords.put("柳州", "109.415532,24.314597");
        cityCoords.put("北海", "109.119254,21.473343");
        
        String coord = cityCoords.getOrDefault(city, "110.290389,25.274214");
        String[] parts = coord.split(",");
        defaultCoord.put("longitude", parts[0]);
        defaultCoord.put("latitude", parts[1]);
        return defaultCoord;
    }
}

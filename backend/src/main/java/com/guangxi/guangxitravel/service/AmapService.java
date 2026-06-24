package com.guangxi.guangxitravel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class AmapService {
    
    @Value("${amap.api.key}")
    private String apiKey;
    
    private static final String GEOCODE_URL = "https://restapi.amap.com/v3/geocode/geo";
    private static final String REVERSE_GEOCODE_URL = "https://restapi.amap.com/v3/geocode/regeo";
    private static final String SEARCH_URL = "https://restapi.amap.com/v3/place/text";
    private static final String DIRECTION_URL = "https://restapi.amap.com/v3/direction/driving";
    
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public Map<String, Object> getCoordinate(String address, String city) {
        try {
            String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
            String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
            
            String url = String.format("%s?key=%s&address=%s&city=%s&output=json",
                    GEOCODE_URL, apiKey, encodedAddress, encodedCity);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());
            
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode geocodes = jsonNode.get("geocodes");
                if (geocodes != null && geocodes.size() > 0) {
                    JsonNode first = geocodes.get(0);
                    Map<String, Object> result = new HashMap<>();
                    result.put("longitude", first.get("location").asText().split(",")[0]);
                    result.put("latitude", first.get("location").asText().split(",")[1]);
                    result.put("formattedAddress", first.get("formatted_address").asText());
                    return result;
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 坐标转地址（逆地理编码）
     */
    public Map<String, Object> getAddress(double longitude, double latitude) {
        try {
            String location = longitude + "," + latitude;
            String url = String.format("%s?key=%s&location=%s&output=json",
                    REVERSE_GEOCODE_URL, apiKey, location);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());
            
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode regeocode = jsonNode.get("regeocode");
                Map<String, Object> result = new HashMap<>();
                result.put("formattedAddress", regeocode.get("formatted_address").asText());
                result.put("addressComponent", regeocode.get("addressComponent"));
                return result;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 搜索周边设施（POI搜索）
     */
    public List<Map<String, Object>> searchNearby(String keywords, String location, int radius) {
        try {
            String encodedKeywords = URLEncoder.encode(keywords, StandardCharsets.UTF_8);
            
            String url = String.format("%s?key=%s&keywords=%s&location=%s&radius=%d&output=json",
                    SEARCH_URL, apiKey, encodedKeywords, location, radius);
            
            System.out.println("高德地图搜索URL: " + url);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());
            
            System.out.println("高德地图响应: " + response.body());
            
            List<Map<String, Object>> results = new ArrayList<>();
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode pois = jsonNode.get("pois");
                if (pois != null) {
                    for (JsonNode poi : pois) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("name", poi.get("name").asText());
                        item.put("address", poi.get("address").asText());
                        item.put("location", poi.get("location").asText());
                        item.put("distance", poi.get("distance").asText());
                        results.add(item);
                    }
                }
            }
            return results;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * 搜索景点附近的美食
     */
    public List<Map<String, Object>> searchNearbyFood(String location, int radius) {
        return searchNearby("美食|餐厅|小吃", location, radius);
    }
    
    /**
     * 搜索景点附近的酒店
     */
    public List<Map<String, Object>> searchNearbyHotel(String location, int radius) {
        return searchNearby("酒店|宾馆|住宿|民宿", location, radius);
    }
    
    /**
     * 按城市搜索酒店（高德 POI 文本搜索，extensions=all 获取评分/图片/价格）
     */
    public List<Map<String, Object>> searchHotels(String keyword, String cityName, int page, int pageSize) {
        try {
            String query = (keyword != null && !keyword.isBlank())
                    ? "酒店|宾馆|住宿|民宿|" + keyword
                    : "酒店|宾馆|住宿|民宿";
            String encodedKeywords = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String encodedCity = URLEncoder.encode(cityName != null ? cityName : "广西", StandardCharsets.UTF_8);

            String url = String.format(
                    "%s?key=%s&keywords=%s&city=%s&citylimit=true&offset=%d&page=%d&extensions=all&output=json",
                    SEARCH_URL, apiKey, encodedKeywords, encodedCity, pageSize, page);

            System.out.println("高德酒店搜索URL: " + url);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());

            List<Map<String, Object>> results = new ArrayList<>();
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode pois = jsonNode.get("pois");
                if (pois != null) {
                    for (JsonNode poi : pois) {
                        results.add(parseHotelPoi(poi));
                    }
                }
            }
            return results;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 根据用户位置搜索附近酒店（extensions=all，返回完整评分/图片/价格）
     */
    public List<Map<String, Object>> searchHotelsNearby(String location, int radius, int pageSize) {
        try {
            String encodedKeywords = URLEncoder.encode("酒店|宾馆|住宿|民宿", StandardCharsets.UTF_8);

            String url = String.format(
                    "%s?key=%s&keywords=%s&location=%s&radius=%d&offset=%d&page=1&extensions=all&output=json",
                    SEARCH_URL, apiKey, encodedKeywords, location, radius, pageSize);

            System.out.println("高德附近酒店搜索URL: " + url);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());

            List<Map<String, Object>> results = new ArrayList<>();
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode pois = jsonNode.get("pois");
                if (pois != null) {
                    for (JsonNode poi : pois) {
                        Map<String, Object> hotel = parseHotelPoi(poi);
                        hotel.put("distance", poi.has("distance") ? poi.get("distance").asText() : "0");
                        results.add(hotel);
                    }
                }
            }
            results.sort(Comparator.comparingInt(h -> {
                try { return Integer.parseInt((String) h.getOrDefault("distance", "0")); }
                catch (NumberFormatException e) { return Integer.MAX_VALUE; }
            }));
            return results;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /** 解析单个酒店 POI 的公共字段 */
    private Map<String, Object> parseHotelPoi(JsonNode poi) {
        Map<String, Object> hotel = new HashMap<>();
        hotel.put("amapId", poi.has("id") ? poi.get("id").asText() : "");
        hotel.put("name", poi.get("name").asText());
        hotel.put("address", poi.has("address") ? poi.get("address").asText() : "");

        String loc = poi.has("location") ? poi.get("location").asText() : "";
        if (!loc.isBlank()) {
            String[] parts = loc.split(",");
            hotel.put("longitude", Double.parseDouble(parts[0]));
            hotel.put("latitude", Double.parseDouble(parts[1]));
        }

        hotel.put("tel", poi.has("tel") ? poi.get("tel").asText() : "");
        hotel.put("keytag", poi.has("keytag") ? poi.get("keytag").asText() : "");
        hotel.put("type", poi.has("type") ? poi.get("type").asText() : "");

        JsonNode bizExt = poi.get("biz_ext");
        if (bizExt != null) {
            if (bizExt.has("rating") && !bizExt.get("rating").isNull()) {
                try {
                    double rating = Double.parseDouble(bizExt.get("rating").asText());
                    hotel.put("starRating", (int) Math.round(rating));
                } catch (NumberFormatException e) { /* ignore */ }
            }
            if (bizExt.has("star") && bizExt.get("star").isArray() && bizExt.get("star").size() > 0) {
                try {
                    String starStr = bizExt.get("star").get(0).asText().replaceAll("[^0-9]", "");
                    if (!starStr.isBlank()) hotel.put("starRating", Integer.parseInt(starStr));
                } catch (NumberFormatException e) { /* ignore */ }
            }
            if (bizExt.has("lowest_price") && bizExt.get("lowest_price").isArray() && bizExt.get("lowest_price").size() > 0) {
                try {
                    hotel.put("minPrice", Double.parseDouble(bizExt.get("lowest_price").get(0).asText().replaceAll("[^0-9.]", "")));
                } catch (NumberFormatException e) { /* ignore */ }
            }
            if (!hotel.containsKey("minPrice") && bizExt.has("cost") && bizExt.get("cost").isArray() && bizExt.get("cost").size() > 0) {
                try {
                    hotel.put("minPrice", Double.parseDouble(bizExt.get("cost").get(0).asText().replaceAll("[^0-9.]", "")));
                } catch (NumberFormatException e) { /* ignore */ }
            }
        }

        if (!hotel.containsKey("starRating")) {
            String t = poi.has("type") ? poi.get("type").asText() : "";
            if (t.contains("五星") || t.contains("5星")) hotel.put("starRating", 5);
            else if (t.contains("四星") || t.contains("4星")) hotel.put("starRating", 4);
            else hotel.put("starRating", 3);
        }

        List<String> photos = new ArrayList<>();
        JsonNode photosNode = poi.get("photos");
        if (photosNode != null && photosNode.isArray()) {
            for (JsonNode photo : photosNode) {
                if (photo.has("url") && !photo.get("url").asText().isBlank()) {
                    photos.add(photo.get("url").asText());
                }
            }
        }
        hotel.put("images", photos.isEmpty() ? "" : String.join(",", photos));

        String amapId = poi.has("id") ? poi.get("id").asText() : "";
        hotel.put("bookingUrl", !amapId.isBlank()
                ? "https://uri.amap.com/detail?poiid=" + amapId
                : "https://www.ly.com/hotel/guangxi");

        return hotel;
    }

    /**
     * 获取驾车路线规划
     */
    public Map<String, Object> getDrivingRoute(String origin, String destination) {
        try {
            String url = String.format("%s?key=%s&origin=%s&destination=%s&output=json",
                    DIRECTION_URL, apiKey, origin, destination);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode jsonNode = objectMapper.readTree(response.body());
            
            if ("1".equals(jsonNode.get("status").asText())) {
                JsonNode route = jsonNode.get("route");
                if (route != null && route.get("paths").size() > 0) {
                    JsonNode path = route.get("paths").get(0);
                    Map<String, Object> result = new HashMap<>();
                    result.put("distance", path.get("distance").asText());
                    result.put("duration", path.get("duration").asText());
                    result.put("steps", path.get("steps"));
                    return result;
                }
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

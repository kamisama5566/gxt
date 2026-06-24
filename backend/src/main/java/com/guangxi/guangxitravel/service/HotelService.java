package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.City;
import com.guangxi.guangxitravel.entity.Hotel;
import com.guangxi.guangxitravel.mapper.CityMapper;
import com.guangxi.guangxitravel.mapper.HotelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HotelService {

    @Autowired
    private HotelMapper hotelMapper;

    @Autowired
    private AmapService amapService;

    @Autowired
    private CityMapper cityMapper;

    public List<Hotel> getAllHotels() {
        return hotelMapper.findAll();
    }

    public Hotel getHotelById(Long id) {
        return hotelMapper.findById(id);
    }

    public List<Hotel> getHotelsByCityId(Long cityId) {
        return hotelMapper.findByCityId(cityId);
    }

    public List<Hotel> getRecommendedHotels() {
        return hotelMapper.findRecommended();
    }

    public List<Hotel> searchHotels(String keyword) {
        return hotelMapper.search(keyword);
    }

    public int countAll() {
        return hotelMapper.countAll();
    }

    /**
     * 纯高德 API 实时搜索
     */
    public List<Hotel> searchWithAmap(String keyword, Long cityId, Integer minStar, Double maxPrice) {
        String cityName = null;
        if (cityId != null) {
            City city = cityMapper.findById(cityId);
            if (city != null) cityName = city.getName();
        }
        if (cityName == null) cityName = "广西";

        List<Map<String, Object>> amapResults = amapService.searchHotels(keyword, cityName, 1, 25);
        List<Hotel> hotels = new ArrayList<>();
        for (Map<String, Object> amap : amapResults) {
            Hotel h = mapToHotel(amap, cityId);
            hotels.add(h);
        }

        if (minStar != null) {
            hotels = hotels.stream()
                    .filter(h -> h.getStarRating() != null && h.getStarRating() >= minStar)
                    .collect(Collectors.toList());
        }
        if (maxPrice != null) {
            hotels = hotels.stream()
                    .filter(h -> h.getMinPrice() != null && h.getMinPrice().doubleValue() <= maxPrice)
                    .collect(Collectors.toList());
        }

        return hotels;
    }

    private Hotel mapToHotel(Map<String, Object> amap, Long cityId) {
        Hotel h = new Hotel();
        h.setName((String) amap.get("name"));
        h.setAddress((String) amap.get("address"));
        h.setLongitude((Double) amap.get("longitude"));
        h.setLatitude((Double) amap.get("latitude"));
        h.setStarRating((Integer) amap.getOrDefault("starRating", 3));
        h.setImages((String) amap.get("images"));
        h.setBookingUrl((String) amap.get("bookingUrl"));
        h.setCityId(cityId);

        // 价格
        if (amap.containsKey("minPrice")) {
            h.setMinPrice(BigDecimal.valueOf((Double) amap.get("minPrice")));
        }

        String keytag = (String) amap.getOrDefault("keytag", "");
        String addr = (String) amap.getOrDefault("address", "");
        String tel = (String) amap.getOrDefault("tel", "");
        h.setDescription((!keytag.isBlank() ? "【" + keytag + "】" : "") + addr
                + (!tel.isBlank() ? " ☎" + tel : ""));
        h.setFacilities(keytag);

        h.setIsRecommended(0);
        return h;
    }

    public List<Hotel> getRecommendedFromAmap() {
        return searchWithAmap("推荐|豪华|精品|度假", null, null, null);
    }

    public List<Hotel> searchNearby(double lng, double lat, int radius) {
        String location = lng + "," + lat;
        List<Map<String, Object>> amapResults = amapService.searchHotelsNearby(location, radius, 20);
        List<Hotel> hotels = new ArrayList<>();
        for (Map<String, Object> amap : amapResults) {
            Hotel h = mapToHotel(amap, null);
            // 距离信息放到设施字段供前端展示
            String dist = (String) amap.getOrDefault("distance", "");
            if (!dist.isBlank()) {
                int meters = Integer.parseInt(dist);
                String distStr = meters >= 1000
                        ? String.format("%.1fkm", meters / 1000.0)
                        : meters + "m";
                h.setFacilities("距你" + distStr);
            }
            hotels.add(h);
        }
        return hotels;
    }

    public Hotel addHotel(Hotel hotel) {
        if (hotel.getIsRecommended() == null) {
            hotel.setIsRecommended(0);
        }
        hotelMapper.insert(hotel);
        return hotel;
    }

    public Hotel updateHotel(Hotel hotel) {
        int result = hotelMapper.update(hotel);
        if (result == 0) {
            throw new RuntimeException("更新失败，记录不存在");
        }
        return hotel;
    }

    public void deleteHotel(Long id) {
        int result = hotelMapper.delete(id);
        if (result == 0) {
            throw new RuntimeException("删除失败，记录不存在");
        }
    }
}

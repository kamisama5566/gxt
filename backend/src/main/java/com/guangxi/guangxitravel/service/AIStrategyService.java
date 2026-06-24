package com.guangxi.guangxitravel.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AIStrategyService {
    
    private static final Map<String, List<Map<String, String>>> FOOD_DATABASE = new HashMap<>();
    private static final Map<String, List<Map<String, String>>> HOTEL_DATABASE = new HashMap<>();
    
    static {
        initFoodData();
        initHotelData();
    }
    
    private static void initFoodData() {
        FOOD_DATABASE.put("阳朔", Arrays.asList(
            createFood("谢三姐啤酒鱼", "阳朔西街108号", "特色啤酒鱼，外酥里嫩，甜而不腻"),
            createFood("大师傅金奖啤酒鱼", "阳朔西街99号", "老字号啤酒鱼，口感鲜美，是阳朔的招牌美食之一"),
            createFood("刘姐农家菜", "阳朔抗战路58号", "农家风味，肥而不腻，入口即化，深受游客喜爱")
        ));
        
        FOOD_DATABASE.put("桂林", Arrays.asList(
            createFood("桂林米粉", "桂林市中心", "正宗桂林米粉，卤水香浓"),
            createFood("荔浦芋扣肉", "桂林市区", "芋头软糯，扣肉肥而不腻"),
            createFood("恭城油茶", "桂林恭城县", "独特的打油茶文化，味道独特")
        ));
        
        FOOD_DATABASE.put("南宁", Arrays.asList(
            createFood("老友粉", "南宁市中山路", "酸辣开胃，南宁特色小吃"),
            createFood("柠檬鸭", "南宁市区", "柠檬清香，鸭肉鲜嫩"),
            createFood("横县鱼生", "南宁横县", "鱼片薄如蝉翼，鲜美无比")
        ));
        
        FOOD_DATABASE.put("柳州", Arrays.asList(
            createFood("螺蛳粉", "柳州市区", "臭香独特，让人欲罢不能"),
            createFood("鸭脚煲", "柳州市区", "鸭脚软烂，汤汁浓郁"),
            createFood("融水糯米饭", "柳州融水县", "糯米软糯，配料丰富")
        ));
        
        FOOD_DATABASE.put("北海", Arrays.asList(
            createFood("海鲜大餐", "北海银滩附近", "新鲜海捕，现烤现吃"),
            createFood("烤生蚝", "北海侨港", "生蚝肥美，蒜蓉烤制"),
            createFood("沙虫粥", "北海市区", "沙虫鲜甜，营养丰富")
        ));
    }
    
    private static void initHotelData() {
        HOTEL_DATABASE.put("阳朔", Arrays.asList(
            createHotel("阳朔西街精品酒店", "阳朔西街北街87号", "位于西街，交通便利，环境优雅，服务周到"),
            createHotel("阳朔时光民宿", "阳朔西街北街100号附1号", "同样在北街，装修风格独特，有浓厚的古镇韵味"),
            createHotel("阳朔源文化客栈", "阳朔北街49-4号", "在北街清街，房间干净整洁，性价比高")
        ));
        
        HOTEL_DATABASE.put("桂林", Arrays.asList(
            createHotel("桂林中心大酒店", "桂林市中心", "交通便利，设施齐全"),
            createHotel("桂林山水间民宿", "桂林象山区", "装修风格独特，视野开阔"),
            createHotel("桂林经济型酒店", "桂林火车站附近", "价格实惠，干净整洁")
        ));
        
        HOTEL_DATABASE.put("南宁", Arrays.asList(
            createHotel("南宁青秀山酒店", "南宁青秀区", "靠近青秀山，环境优美"),
            createHotel("南宁民族大道酒店", "南宁民族大道", "市中心，交通便利"),
            createHotel("南宁经济型连锁", "南宁火车站", "价格实惠，干净整洁")
        ));
        
        HOTEL_DATABASE.put("柳州", Arrays.asList(
            createHotel("柳州五星酒店", "柳州市中心", "高端设施，服务一流"),
            createHotel("柳州特色民宿", "柳州老城区", "体验当地生活，文化浓厚"),
            createHotel("柳州快捷酒店", "柳州火车站", "价格实惠，交通便利")
        ));
        
        HOTEL_DATABASE.put("北海", Arrays.asList(
            createHotel("北海银滩度假酒店", "北海银滩", "海景房，沙滩零距离"),
            createHotel("北海侨港民宿", "北海侨港镇", "渔村风情，海鲜方便"),
            createHotel("北海市区酒店", "北海市中心", "交通便利，购物方便")
        ));
    }
    
    private static Map<String, String> createFood(String name, String address, String description) {
        Map<String, String> food = new HashMap<>();
        food.put("name", name);
        food.put("address", address);
        food.put("description", description);
        return food;
    }
    
    private static Map<String, String> createHotel(String name, String address, String description) {
        Map<String, String> hotel = new HashMap<>();
        hotel.put("name", name);
        hotel.put("address", address);
        hotel.put("description", description);
        return hotel;
    }
    
    public Map<String, Object> generateStrategy(String spotName, String cityName) {
        Map<String, Object> strategy = new HashMap<>();
        
        // 获取城市名称（简化处理）
        String city = extractCityName(cityName);
        
        // 附近美食
        strategy.put("nearbyFood", FOOD_DATABASE.getOrDefault(city, getDefaultFood()));
        
        // 附近住宿
        strategy.put("nearbyHotel", HOTEL_DATABASE.getOrDefault(city, getDefaultHotel()));
        
        // 游玩攻略
        strategy.put("tourGuide", generateTourGuide(spotName, city));
        
        // 最佳时间
        strategy.put("bestTime", generateBestTime());
        
        // 设施
        strategy.put("facilities", generateFacilities());
        
        return strategy;
    }
    
    private String extractCityName(String fullCityName) {
        if (fullCityName == null) return "桂林";
        if (fullCityName.contains("阳朔")) return "阳朔";
        if (fullCityName.contains("桂林")) return "桂林";
        if (fullCityName.contains("南宁")) return "南宁";
        if (fullCityName.contains("柳州")) return "柳州";
        if (fullCityName.contains("北海")) return "北海";
        return "桂林";
    }
    
    private List<Map<String, String>> getDefaultFood() {
        return Arrays.asList(
            createFood("当地特色小吃", "景区附近", "品尝当地特色美食"),
            createFood("特色餐厅", "市区", "体验当地饮食文化"),
            createFood("农家菜", "郊区", "品尝地道农家风味")
        );
    }
    
    private List<Map<String, String>> getDefaultHotel() {
        return Arrays.asList(
            createHotel("精品酒店", "市中心", "交通便利，环境优雅"),
            createHotel("特色民宿", "景区附近", "装修风格独特，体验当地文化"),
            createHotel("经济型酒店", "交通枢纽", "价格实惠，干净整洁")
        );
    }
    
    private String generateTourGuide(String spotName, String city) {
        return String.format("%s游览攻略：\n\n" +
                "最佳游览时间：%s\n\n" +
                "建议游玩时长：3-4小时\n\n" +
                "游览路线建议：入口 → 主景区 → 观景台 → 特色体验区 → 出口\n\n" +
                "注意事项：\n" +
                "1. 建议早上9点前到达，避开人流高峰\n" +
                "2. 穿着舒适的运动鞋\n" +
                "3. 携带防晒用品和饮用水\n" +
                "4. 尊重当地风俗习惯", 
                spotName, getBestTimeByCity(city));
    }
    
    private String getBestTimeByCity(String city) {
        switch (city) {
            case "阳朔":
            case "桂林":
                return "春秋两季（3-5月、9-11月）气候最为宜人";
            case "北海":
                return "夏季（6-8月）适合海滩活动，注意防晒";
            case "南宁":
                return "秋冬季节（10-2月）气候温和舒适";
            default:
                return "春秋两季气候最为宜人";
        }
    }
    
    private String generateBestTime() {
        return "建议游玩时长：3-4小时，最佳游览时间为上午9-11点或下午3-5点";
    }
    
    private List<Map<String, String>> generateFacilities() {
        return Arrays.asList(
            createFacility("停车场", "充足"),
            createFacility("卫生间", "多处分布"),
            createFacility("餐厅", "景区内有多家餐厅"),
            createFacility("导游服务", "提供"),
            createFacility("WiFi", "覆盖"),
            createFacility("无障碍设施", "部分区域")
        );
    }
    
    private Map<String, String> createFacility(String name, String status) {
        Map<String, String> facility = new HashMap<>();
        facility.put("name", name);
        facility.put("status", status);
        return facility;
    }
}

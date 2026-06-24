package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.City;
import com.guangxi.guangxitravel.entity.Spot;
import com.guangxi.guangxitravel.mapper.CityMapper;
import com.guangxi.guangxitravel.mapper.SpotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CityService {
    
    @Autowired
    private CityMapper cityMapper;
    
    @Autowired
    private SpotMapper spotMapper;
    
    public List<City> getAllCities() {
        List<City> cities = cityMapper.findAll();
        
        List<String> cityDescriptions = List.of(
            "南宁", "桂林", "柳州", "北海", "梧州",
            "玉林", "百色", "河池", "钦州",
            "防城港", "贵港", "崇左", "来宾", "贺州"
        );
        
        String[] descriptions = {
            "广西壮族自治区首府，中国绿城，拥有青秀山、大明山等著名景点，是政治、经济、文化中心。",
            "桂林山水甲天下，漓江、象鼻山、阳朔西街享誉世界，是中国最具代表性的旅游城市之一。",
            "广西工业重镇，以螺粉闻名天下，拥有鱼峰山、柳侯公园等景点，山水与工业完美融合。",
            "北部湾畔的明珠，银滩绵延十里，涠洲岛火山地质奇观，海鲜美食天堂。",
            "千年古城，岭南文化发源地，骑楼城保存完整，六堡茶飘香四海。",
            "岭南都会，云天文化城，大容山国家森林公园，玉林牛巴等传统美食文化。",
            "红色革命圣地，百色起义纪念馆，通灵大峡谷，乐业天坑群世界奇观。",
            "世界长寿之乡，巴马长寿村，七百弄国家地质公园，刘三姐故乡。",
            "中华白海豚之乡，三娘湾看海豚，刘冯故居缅怀历史，坭兴陶非遗文化。",
            "中国唯一与东盟海陆河相连的城市，金滩、白浪滩、十万大山，边关风情浓郁。",
            "荷城美誉，西山风景名胜区，大藤峡峡谷奇观，太平天国金田起义地。",
            "中国糖都，德天跨国瀑布，花山岩画世界遗产，中越边境风情。",
            "桂中腹地，金秀大瑶山，圣堂山云海，壮族文化发源地之一。",
            "世界长寿市，黄姚古镇千年古韵，姑婆山国家森林公园，客家文化浓厚。"
        };
        
        return cities.stream().map(city -> {
            List<Spot> spots = spotMapper.findByCityId(city.getId());
            city.setSpotCount(spots.size());

            // 如果数据库没有图片，从第一个景点获取
            if (city.getImage() == null || city.getImage().isEmpty()) {
                if (!spots.isEmpty() && spots.get(0).getImages() != null) {
                    String[] images = spots.get(0).getImages().split(",");
                    if (images.length > 0) {
                        String img = images[0].trim()
                            .replace("[", "")
                            .replace("]", "")
                            .replace("\"", "")
                            .trim();
                        if (!img.isEmpty()) {
                            city.setImage(img);
                        }
                    }
                }
            }

            // 如果数据库没有描述，用硬编码兜底
            if (city.getDescription() == null || city.getDescription().isEmpty()) {
                int index = cityDescriptions.indexOf(city.getName());
                if (index >= 0 && index < descriptions.length) {
                    city.setDescription(descriptions[index]);
                } else {
                    city.setDescription("探索这座城市的独特魅力");
                }
            }

            return city;
        }).collect(Collectors.toList());
    }
    
    public City getCityById(Long id) {
        return cityMapper.findById(id);
    }

    public City updateCity(City city) {
        cityMapper.update(city);
        return cityMapper.findById(city.getId());
    }
}
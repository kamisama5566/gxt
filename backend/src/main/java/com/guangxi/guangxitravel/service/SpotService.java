package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.Spot;
import com.guangxi.guangxitravel.mapper.SpotMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SpotService {

    @Autowired
    private SpotMapper spotMapper;

    public List<Spot> getSpotsByCityId(Long cityId) {
        return spotMapper.findByCityId(cityId);
    }

    public List<Spot> getAllSpots() {
        return spotMapper.findAll();
    }

    public List<Spot> getSpotsForExplore() {
        return spotMapper.findForExplore();
    }

    public Spot getSpotById(Long id) {
        return spotMapper.findById(id);
    }

    public Spot addSpot(Spot spot) {
        if (spot.getShowInExplore() == null) {
            spot.setShowInExplore(0);
        }
        spotMapper.insert(spot);
        return spot;
    }

    public Spot updateSpot(Spot spot) {
        int result = spotMapper.update(spot);
        if (result == 0) {
            throw new RuntimeException("更新失败，记录不存在");
        }
        return spot;
    }

    public void deleteSpot(Long id) {
        int result = spotMapper.delete(id);
        if (result == 0) {
            throw new RuntimeException("删除失败，记录不存在");
        }
    }

    public List<Spot> getSpotsByTags(List<String> tags) {
        List<Spot> allSpots = spotMapper.findAll();
        
        if (tags == null || tags.isEmpty()) {
            return allSpots;
        }
        
        return allSpots.stream()
            .filter(spot -> {
                try {
                    if (spot.getTags() == null || spot.getTags().isEmpty()) {
                        return false;
                    }
                    
                    String tagsJson = spot.getTags();
                    
                    // 检查是否包含所有选中的标签（AND关系）
                    for (String tag : tags) {
                        if (!tagsJson.contains("\"" + tag + "\"")) {
                            return false;
                        }
                    }
                    return true;
                } catch (Exception e) {
                    return false;
                }
            })
            .collect(Collectors.toList());
    }

    public Map<String, Long> getTagStatistics() {
        List<Spot> allSpots = spotMapper.findAll();
        Map<String, Long> tagCount = new HashMap<>();
        
        System.out.println("开始统计标签，总景点数: " + allSpots.size());
        
        for (Spot spot : allSpots) {
            try {
                System.out.println("处理景点 " + spot.getId() + " 的标签: " + spot.getTags());
                
                if (spot.getTags() != null && !spot.getTags().isEmpty()) {
                    String tagsJson = spot.getTags();
                    
                    // 更健壮的JSON数组解析
                    if (tagsJson.startsWith("[") && tagsJson.endsWith("]")) {
                        // 移除方括号和引号，然后分割
                        String cleaned = tagsJson.substring(1, tagsJson.length() - 1)
                                                      .replace("\"", "")
                                                      .replace("'", "");
                        
                        if (!cleaned.isEmpty()) {
                            String[] tagArray = cleaned.split(",");
                            for (String tag : tagArray) {
                                tag = tag.trim();
                                if (!tag.isEmpty()) {
                                    tagCount.put(tag, tagCount.getOrDefault(tag, 0L) + 1);
                                    System.out.println("统计标签: " + tag);
                                }
                            }
                        }
                    } else {
                        System.out.println("警告: 景点 " + spot.getId() + " 的tags格式不正确: " + tagsJson);
                    }
                }
            } catch (Exception e) {
                System.err.println("解析景点 " + spot.getId() + " 的标签时出错: " + e.getMessage());
            }
        }
        
        System.out.println("标签统计结果: " + tagCount);
        
        return tagCount.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (e1, e2) -> e1,
                LinkedHashMap::new
            ));
    }
    
    public int getSpotCount() {
        return spotMapper.countAll();
    }
}

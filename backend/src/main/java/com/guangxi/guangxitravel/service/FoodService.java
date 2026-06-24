package com.guangxi.guangxitravel.service;

import com.guangxi.guangxitravel.entity.Food;
import com.guangxi.guangxitravel.mapper.FoodMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoodService {

    @Autowired
    private FoodMapper foodMapper;

    @Cacheable(value = "foodsByCity", key = "#cityId")
    public List<Food> getFoodsByCityId(Long cityId) {
        return foodMapper.findByCityId(cityId);
    }

    @Cacheable("foodsAll")
    public List<Food> getAllFoods() {
        return foodMapper.findAll();
    }

    @Cacheable("foodsRecommended")
    public List<Food> getRecommendedFoods() {
        return foodMapper.findRecommended();
    }

    public Food getFoodById(Long id) {
        return foodMapper.findById(id);
    }

    public List<Food> getFoodsByCategory(String category) {
        return foodMapper.findByCategory(category);
    }

    public List<Food> searchFoods(String keyword) {
        return foodMapper.search(keyword);
    }

    @CacheEvict(value = {"foodsAll", "foodsRecommended", "foodsByCity"}, allEntries = true)
    public Food addFood(Food food) {
        if (food.getIsRecommended() == null) {
            food.setIsRecommended(0);
        }
        foodMapper.insert(food);
        return food;
    }

    @CacheEvict(value = {"foodsAll", "foodsRecommended", "foodsByCity"}, allEntries = true)
    public Food updateFood(Food food) {
        int result = foodMapper.update(food);
        if (result == 0) {
            throw new RuntimeException("更新失败，记录不存在");
        }
        return food;
    }

    @CacheEvict(value = {"foodsAll", "foodsRecommended", "foodsByCity"}, allEntries = true)
    public void deleteFood(Long id) {
        int result = foodMapper.delete(id);
        if (result == 0) {
            throw new RuntimeException("删除失败，记录不存在");
        }
    }
}

package com.guangxi.guangxitravel.service;

import org.junit.jupiter.api.Test;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import static org.assertj.core.api.Assertions.assertThat;

class FoodServiceCacheTest {

    @Test
    void readMethodsDeclareCacheableAnnotations() throws NoSuchMethodException {
        assertThat(FoodService.class.getMethod("getAllFoods").getAnnotation(Cacheable.class).value())
                .containsExactly("foodsAll");
        assertThat(FoodService.class.getMethod("getRecommendedFoods").getAnnotation(Cacheable.class).value())
                .containsExactly("foodsRecommended");
        assertThat(FoodService.class.getMethod("getFoodsByCityId", Long.class).getAnnotation(Cacheable.class).value())
                .containsExactly("foodsByCity");
    }

    @Test
    void writeMethodsEvictFoodCaches() throws NoSuchMethodException {
        CacheEvict addEvict = FoodService.class
                .getMethod("addFood", com.guangxi.guangxitravel.entity.Food.class)
                .getAnnotation(CacheEvict.class);
        CacheEvict updateEvict = FoodService.class
                .getMethod("updateFood", com.guangxi.guangxitravel.entity.Food.class)
                .getAnnotation(CacheEvict.class);
        CacheEvict deleteEvict = FoodService.class
                .getMethod("deleteFood", Long.class)
                .getAnnotation(CacheEvict.class);

        assertThat(addEvict.allEntries()).isTrue();
        assertThat(updateEvict.allEntries()).isTrue();
        assertThat(deleteEvict.allEntries()).isTrue();
        assertThat(addEvict.value()).containsExactly("foodsAll", "foodsRecommended", "foodsByCity");
    }
}

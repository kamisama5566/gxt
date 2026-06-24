package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.Food;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FoodMapper {

    @Select("SELECT * FROM food WHERE city_id = #{cityId}")
    List<Food> findByCityId(Long cityId);

    @Select("SELECT * FROM food")
    List<Food> findAll();

    @Select("SELECT * FROM food WHERE is_recommended = 1 ORDER BY id LIMIT 20")
    List<Food> findRecommended();

    @Select("SELECT * FROM food WHERE id = #{id}")
    Food findById(Long id);

    @Select("SELECT * FROM food WHERE category = #{category}")
    List<Food> findByCategory(String category);

    @Select("SELECT * FROM food WHERE name LIKE CONCAT('%', #{keyword}, '%')")
    List<Food> search(String keyword);

    @Insert("INSERT INTO food (name, city_id, description, images, category, " +
            "price, restaurant, address, is_recommended) " +
            "VALUES (#{name}, #{cityId}, #{description}, #{images}, #{category}, " +
            "#{price}, #{restaurant}, #{address}, #{isRecommended})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Food food);

    @Update("UPDATE food SET name = #{name}, city_id = #{cityId}, " +
            "description = #{description}, images = #{images}, category = #{category}, " +
            "price = #{price}, restaurant = #{restaurant}, address = #{address}, " +
            "is_recommended = #{isRecommended} WHERE id = #{id}")
    int update(Food food);

    @Delete("DELETE FROM food WHERE id = #{id}")
    int delete(Long id);

    @Select("SELECT COUNT(*) FROM food")
    int countAll();
}

package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.Hotel;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface HotelMapper {

    @Select("SELECT * FROM hotel")
    List<Hotel> findAll();

    @Select("SELECT * FROM hotel WHERE id = #{id}")
    Hotel findById(Long id);

    @Select("SELECT * FROM hotel WHERE city_id = #{cityId}")
    List<Hotel> findByCityId(Long cityId);

    @Select("SELECT * FROM hotel WHERE is_recommended = 1 ORDER BY id LIMIT 20")
    List<Hotel> findRecommended();

    @Select("SELECT * FROM hotel WHERE name LIKE CONCAT('%', #{keyword}, '%')")
    List<Hotel> search(String keyword);

    @Select("SELECT COUNT(*) FROM hotel")
    int countAll();

    @Insert("INSERT INTO hotel (name, city_id, description, images, address, " +
            "star_rating, min_price, latitude, longitude, facilities, is_recommended, booking_url) " +
            "VALUES (#{name}, #{cityId}, #{description}, #{images}, #{address}, " +
            "#{starRating}, #{minPrice}, #{latitude}, #{longitude}, #{facilities}, #{isRecommended}, #{bookingUrl})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Hotel hotel);

    @Update("UPDATE hotel SET name = #{name}, city_id = #{cityId}, " +
            "description = #{description}, images = #{images}, address = #{address}, " +
            "star_rating = #{starRating}, min_price = #{minPrice}, latitude = #{latitude}, " +
            "longitude = #{longitude}, facilities = #{facilities}, " +
            "is_recommended = #{isRecommended}, booking_url = #{bookingUrl} WHERE id = #{id}")
    int update(Hotel hotel);

    @Delete("DELETE FROM hotel WHERE id = #{id}")
    int delete(Long id);
}

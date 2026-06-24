package com.guangxi.guangxitravel.mapper;



import com.guangxi.guangxitravel.entity.Favorite;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FavoriteMapper {
    
    @Select("SELECT f.*, s.name as spotName, s.images as spotImages FROM favorite f " +
            "LEFT JOIN spot s ON f.spot_id = s.id WHERE f.user_id = #{userId} ORDER BY f.create_time DESC")
    List<Favorite> findByUserId(Long userId);
    
    @Select("SELECT * FROM favorite WHERE user_id = #{userId} AND spot_id = #{spotId}")
    Favorite findByUserIdAndSpotId(@Param("userId") Long userId, @Param("spotId") Long spotId);
    
    @Insert("INSERT INTO favorite(user_id, spot_id, create_time) VALUES(#{userId}, #{spotId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Favorite favorite);
    
    @Delete("DELETE FROM favorite WHERE user_id = #{userId} AND spot_id = #{spotId}")
    int deleteByUserIdAndSpotId(@Param("userId") Long userId, @Param("spotId") Long spotId);
}

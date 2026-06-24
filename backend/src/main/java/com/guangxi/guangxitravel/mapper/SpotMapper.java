package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.Spot;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface SpotMapper {
    
    @Select("SELECT * FROM spot WHERE city_id = #{cityId}")
    List<Spot> findByCityId(Long cityId);
    
    @Select("SELECT * FROM spot")
    List<Spot> findAll();
    
    @Select("SELECT * FROM spot WHERE show_in_explore = 1 ORDER BY id LIMIT 10")
    List<Spot> findForExplore();
    
    @Select("SELECT * FROM spot WHERE id = #{id}")
    Spot findById(Long id);
    
    @Select("SELECT * FROM spot")
    List<Spot> findAllWithTags();
    
    @Insert("INSERT INTO spot (name, city_id, description, images, tags, show_in_explore) " +
            "VALUES (#{name}, #{cityId}, #{description}, #{images}, #{tags}, #{showInExplore})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Spot spot);
    
    @Update("UPDATE spot SET name = #{name}, city_id = #{cityId}, " +
            "description = #{description}, images = #{images}, tags = #{tags}, " +
            "show_in_explore = #{showInExplore} " +
            "WHERE id = #{id}")
    int update(Spot spot);
    
    @Delete("DELETE FROM spot WHERE id = #{id}")
    int delete(Long id);
    
    @Select("SELECT COUNT(*) FROM spot")
    int countAll();
}
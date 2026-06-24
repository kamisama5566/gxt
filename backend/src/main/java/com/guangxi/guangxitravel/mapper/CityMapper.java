package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.City;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface CityMapper {

    @Select("SELECT * FROM city")
    List<City> findAll();

    @Select("SELECT * FROM city WHERE id = #{id}")
    City findById(Long id);

    @Update("UPDATE city SET name = #{name}, description = #{description}, image = #{image} WHERE id = #{id}")
    int update(City city);
}
package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.VirtualItem;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface VirtualItemMapper {
    @Select("SELECT * FROM virtual_item WHERE status = 1 ORDER BY sort_order ASC, id ASC")
    List<VirtualItem> findAllAvailable();
    
    @Select("SELECT * FROM virtual_item ORDER BY sort_order ASC, id ASC")
    List<VirtualItem> findAll();
    
    @Insert("INSERT INTO virtual_item (name, description, price, icon, category, status, sort_order) " +
            "VALUES (#{name}, #{description}, #{price}, #{icon}, #{category}, #{status}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(VirtualItem item);
    
    @Update("UPDATE virtual_item SET name=#{name}, description=#{description}, price=#{price}, " +
            "icon=#{icon}, category=#{category}, status=#{status}, sort_order=#{sortOrder} WHERE id=#{id}")
    int update(VirtualItem item);
    
    @Delete("DELETE FROM virtual_item WHERE id=#{id}")
    int deleteById(Integer id);
}

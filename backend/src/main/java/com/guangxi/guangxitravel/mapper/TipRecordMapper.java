package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.TipRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface TipRecordMapper {
    @Insert("INSERT INTO tip_record (user_id, item_id, item_name, price, message) " +
            "VALUES (#{userId}, #{itemId}, #{itemName}, #{price}, #{message})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TipRecord record);
    
    @Select("SELECT * FROM tip_record WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT 20")
    List<TipRecord> findByUserId(Integer userId);
    
    @Select("SELECT * FROM tip_record ORDER BY create_time DESC LIMIT 50")
    List<TipRecord> findRecent();
}

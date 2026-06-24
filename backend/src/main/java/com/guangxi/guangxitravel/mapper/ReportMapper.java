package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.Report;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ReportMapper {
    
    @Select("SELECT r.*, u.nickname as username FROM report r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "ORDER BY r.create_time DESC")
    List<Report> findAll();
    
    @Select("SELECT r.*, u.nickname as username FROM report r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.status = 0 ORDER BY r.create_time DESC")
    List<Report> findPending();
    
    @Select("SELECT * FROM report WHERE id = #{id}")
    Report findById(Long id);
    
    @Insert("INSERT INTO report(user_id, target_type, target_id, reason, status, create_time) " +
            "VALUES(#{userId}, #{targetType}, #{targetId}, #{reason}, 0, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Report report);
    
    @Update("UPDATE report SET status = #{status}, handle_result = #{handleResult}, " +
            "handle_user_id = #{handleUserId}, handle_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status, 
                     @Param("handleResult") String handleResult, @Param("handleUserId") Long handleUserId);
    
    @Delete("DELETE FROM report WHERE id = #{id}")
    int deleteById(Long id);
}

package com.guangxi.guangxitravel.mapper;


import com.guangxi.guangxitravel.entity.Comment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface CommentMapper {
    
    @Select("SELECT * FROM comment WHERE spot_id = #{spotId} AND status = 1 ORDER BY create_time DESC")
    List<Comment> findBySpotId(Long spotId);
    
    @Select("SELECT * FROM comment WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Comment> findByUserId(Long userId);
    
    @Select("SELECT * FROM comment ORDER BY create_time DESC")
    List<Comment> findAll();
    
    @Insert("INSERT INTO comment(spot_id, user_id, content, rating, status, create_time) " +
            "VALUES(#{spotId}, #{userId}, #{content}, #{rating}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Comment comment);
    
    @Update("UPDATE comment SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM comment WHERE id = #{id}")
    int deleteById(Long id);
}

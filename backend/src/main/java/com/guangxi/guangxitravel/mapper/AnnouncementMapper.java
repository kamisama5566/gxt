package com.guangxi.guangxitravel.mapper;



import com.guangxi.guangxitravel.entity.Announcement;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AnnouncementMapper {
    
    @Select("SELECT * FROM announcement WHERE status = 1 ORDER BY publish_time DESC")
    List<Announcement> findPublished();
    
    @Select("SELECT * FROM announcement ORDER BY publish_time DESC")
    List<Announcement> findAll();
    
    @Select("SELECT * FROM announcement WHERE id = #{id}")
    Announcement findById(Long id);
    
    @Insert("INSERT INTO announcement(title, content, type, status, publish_time) " +
            "VALUES(#{title}, #{content}, #{type}, #{status}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Announcement announcement);
    
    @Update("UPDATE announcement SET title=#{title}, content=#{content}, type=#{type}, status=#{status} WHERE id=#{id}")
    int update(Announcement announcement);
    
    @Delete("DELETE FROM announcement WHERE id = #{id}")
    int deleteById(Long id);
}

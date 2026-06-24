package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.Post;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface PostMapper {
    
    @Select("SELECT p.*, u.username, u.avatar FROM post p LEFT JOIN user u ON p.user_id = u.id WHERE p.status = 0 ORDER BY p.like_count DESC, p.create_time DESC LIMIT #{limit}")
    List<Post> findAll(@Param("limit") int limit);
    
    @Select("SELECT p.*, u.username, u.avatar FROM post p LEFT JOIN user u ON p.user_id = u.id WHERE p.status = 0 AND (#{keyword} IS NULL OR p.content LIKE CONCAT('%', #{keyword}, '%')) AND (#{tag} IS NULL OR p.tags LIKE CONCAT('%', #{tag}, '%')) ORDER BY CASE WHEN #{tab} = 'hot' THEN p.like_count ELSE 0 END DESC, p.create_time DESC LIMIT #{offset}, #{size}")
    List<Post> findWithFilters(@Param("page") int page, @Param("size") int size, @Param("tab") String tab, @Param("keyword") String keyword, @Param("tag") String tag, @Param("offset") int offset);
    
    @Select("SELECT p.*, u.nickname as username FROM post p LEFT JOIN user u ON p.user_id = u.id WHERE p.user_id = #{userId} AND p.status = 0 ORDER BY p.create_time DESC")
    List<Post> findByUserId(Long userId);
    
    @Select("SELECT p.*, u.nickname as username FROM post p LEFT JOIN user u ON p.user_id = u.id WHERE p.id = #{id} AND p.status = 0")
    Post findById(Long id);
    
    @Insert("INSERT INTO post(user_id, content, images, spot_id, spot_name, like_count, comment_count, favorite_count, status, create_time, update_time) " +
            "VALUES(#{userId}, #{content}, #{images}, #{spotId}, #{spotName}, 0, 0, 0, 0, NOW(), NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Post post);

    @Update("UPDATE post SET videos = #{videos} WHERE id = #{id}")
    int updateVideos(@Param("id") Long id, @Param("videos") String videos);
    
    @Update("UPDATE post SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(Long id);
    
    @Update("UPDATE post SET like_count = like_count - 1 WHERE id = #{id}")
    int decrementLikeCount(Long id);
    
    @Update("UPDATE post SET comment_count = comment_count + 1 WHERE id = #{id}")
    int incrementCommentCount(Long id);
    
    @Update("UPDATE post SET comment_count = comment_count - 1 WHERE id = #{id}")
    int decrementCommentCount(Long id);
    
    @Update("UPDATE post SET favorite_count = favorite_count + 1 WHERE id = #{id}")
    int incrementFavoriteCount(Long id);
    
    @Update("UPDATE post SET favorite_count = favorite_count - 1 WHERE id = #{id}")
    int decrementFavoriteCount(Long id);
    
    @Update("UPDATE post SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM post WHERE id = #{id}")
    int deleteById(Long id);
    
    @Delete("DELETE FROM post WHERE id = #{id}")
    int deletePost(Long id);

    @Select("<script>SELECT p.*, u.nickname as username FROM post p LEFT JOIN user u ON p.user_id = u.id WHERE p.status = 0 AND p.id IN <foreach item='id' collection='ids' open='(' separator=',' close=')'>#{id}</foreach> ORDER BY p.create_time DESC</script>")
    List<Post> findByIds(@Param("ids") List<Long> ids);

    @Select("SELECT spot_name, COUNT(*) as cnt FROM post WHERE status = 0 AND spot_name IS NOT NULL AND spot_name != '' AND create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) GROUP BY spot_name ORDER BY cnt DESC LIMIT #{limit}")
    List<Map<String, Object>> findHotSpotNames(@Param("limit") int limit);
}

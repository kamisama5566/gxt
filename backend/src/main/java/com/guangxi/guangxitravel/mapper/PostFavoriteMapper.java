package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.PostFavorite;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PostFavoriteMapper {
    
    @Select("SELECT * FROM post_favorite WHERE post_id = #{postId} AND user_id = #{userId}")
    PostFavorite findByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);
    
    @Select("SELECT pf.*, p.content, p.images, p.username FROM post_favorite pf " +
            "LEFT JOIN post p ON pf.post_id = p.id " +
            "WHERE pf.user_id = #{userId} ORDER BY pf.create_time DESC")
    List<PostFavorite> findByUserId(Long userId);
    
    @Insert("INSERT INTO post_favorite(post_id, user_id, create_time) VALUES(#{postId}, #{userId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostFavorite postFavorite);
    
    @Delete("DELETE FROM post_favorite WHERE post_id = #{postId} AND user_id = #{userId}")
    int deleteByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);
}

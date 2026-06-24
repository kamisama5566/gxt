package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.PostLike;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PostLikeMapper {
    
    @Select("SELECT * FROM post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    PostLike findByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);
    
    @Insert("INSERT INTO post_like(post_id, user_id, create_time) VALUES(#{postId}, #{userId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostLike postLike);
    
    @Delete("DELETE FROM post_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int deleteByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);

    @Select("SELECT post_id FROM post_like WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Long> findPostIdsByUserId(@Param("userId") Long userId);

    @Select("SELECT pl.*, u.nickname as username FROM post_like pl LEFT JOIN user u ON pl.user_id = u.id WHERE pl.post_id = #{postId} ORDER BY pl.create_time DESC")
    List<PostLike> findByPostId(@Param("postId") Long postId);
}

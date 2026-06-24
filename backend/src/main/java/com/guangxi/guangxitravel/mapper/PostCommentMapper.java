package com.guangxi.guangxitravel.mapper;

import com.guangxi.guangxitravel.entity.PostComment;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface PostCommentMapper {
    
    @Select("SELECT pc.*, u.nickname as username FROM post_comment pc " +
            "LEFT JOIN user u ON pc.user_id = u.id " +
            "WHERE pc.post_id = #{postId} AND pc.status = 1 ORDER BY pc.create_time DESC")
    List<PostComment> findByPostId(Long postId);
    
    @Select("SELECT pc.*, u.nickname as username FROM post_comment pc " +
            "LEFT JOIN user u ON pc.user_id = u.id " +
            "WHERE pc.status = 0 ORDER BY pc.create_time DESC")
    List<PostComment> findPending();
    
    @Select("SELECT * FROM post_comment WHERE id = #{id}")
    PostComment findById(Long id);
    
    @Insert("INSERT INTO post_comment(post_id, user_id, content, status, create_time) " +
            "VALUES(#{postId}, #{userId}, #{content}, 0, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PostComment postComment);
    
    @Update("UPDATE post_comment SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    @Delete("DELETE FROM post_comment WHERE id = #{id}")
    int deleteById(Long id);

    @Select("SELECT DISTINCT post_id FROM post_comment WHERE user_id = #{userId}")
    List<Long> findPostIdsByUserId(@Param("userId") Long userId);
}

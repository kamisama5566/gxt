package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostFavorite {
    private Long id;
    private Long postId;
    private Long userId;
    private LocalDateTime createTime;

    // JOIN from post table
    private String content;
    private String images;
    private String username;
}

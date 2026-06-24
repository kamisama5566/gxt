package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostLike {
    private Long id;
    private Long postId;
    private Long userId;
    private LocalDateTime createTime;
    // 非数据库字段
    private String username;
}

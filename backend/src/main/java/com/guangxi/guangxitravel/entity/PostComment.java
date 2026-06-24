package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PostComment {
    private Long id;
    private Long postId;
    private Long userId;
    private String username;
    private String content;
    private LocalDateTime createTime;
    private Integer status; // 0: 待审核, 1: 已通过, 2: 已拒绝
}

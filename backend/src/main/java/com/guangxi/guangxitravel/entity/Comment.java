package com.guangxi.guangxitravel.entity;



import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long spotId;
    private Long userId;
    private String content;
    private Integer rating;
    private LocalDateTime createTime;
    private Integer status; // 0: 待审核, 1: 已通过, 2: 已拒绝
}

package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Post {
    private Long id;
    private Long userId;
    private String content;
    private String images;
    private String videos; // 视频URL列表，逗号分隔
    private String tags; // 新增：标签字段，JSON数组格式
    private Long spotId;
    private String spotName;
    private Integer likeCount;
    private Integer commentCount;
    private Integer favoriteCount;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 非数据库字段，用于前端展示
    private String username;
    private String avatar;
    private Boolean isVerified;
    private Integer level;
    private List<PostComment> lastComments;

}

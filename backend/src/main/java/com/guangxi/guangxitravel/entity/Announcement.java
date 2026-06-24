package com.guangxi.guangxitravel.entity;



import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Announcement {
    private Long id;
    private String title;
    private String content;
    private Integer type; // 0: 普通公告, 1: 重要公告
    private LocalDateTime publishTime;
    private Integer status; // 0: 草稿, 1: 已发布
}

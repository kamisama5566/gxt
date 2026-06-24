package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Report {
    private Long id;
    private Long userId; // 举报者ID
    private String targetType; // post 或 comment
    private Long targetId;
    private String reason;
    private LocalDateTime createTime;
    private Integer status; // 0: 待处理, 1: 已处理, 2: 已驳回
    private String handleResult;
    private Long handleUserId;
    private LocalDateTime handleTime;
}

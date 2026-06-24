package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SearchLog {
    private Long id;
    private String keyword;
    private Long userId;
    private LocalDateTime createTime;
}

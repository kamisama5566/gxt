package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class VirtualItem {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private String icon;
    private String category;
    private Integer status;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

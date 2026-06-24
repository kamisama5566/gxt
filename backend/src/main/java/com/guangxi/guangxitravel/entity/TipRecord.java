package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TipRecord {
    private Integer id;
    private Integer userId;
    private Integer itemId;
    private String itemName;
    private BigDecimal price;
    private String message;
    private LocalDateTime createTime;
}

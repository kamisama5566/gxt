package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class Food {
    private Long id;
    private String name;
    private Long cityId;
    private String description;
    private String images;
    private String category;
    private BigDecimal price;
    private String restaurant;
    private String address;
    private Integer isRecommended;
}

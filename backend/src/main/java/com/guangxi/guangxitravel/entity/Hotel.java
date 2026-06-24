package com.guangxi.guangxitravel.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class Hotel {
    private Long id;
    private String name;
    private Long cityId;
    private String description;
    private String images;
    private String address;
    private Integer starRating;
    private BigDecimal minPrice;
    private Double latitude;
    private Double longitude;
    private String facilities;
    private Integer isRecommended;
    private String bookingUrl;
}

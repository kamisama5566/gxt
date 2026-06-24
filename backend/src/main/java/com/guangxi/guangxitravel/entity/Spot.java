package com.guangxi.guangxitravel.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.math.BigDecimal;

@Data
public class Spot {
    private Long id;
    private String name;
    private Long cityId;
    private String description;
    private String images;
    private String tags;
    private BigDecimal ticketPrice;
    private Double latitude;
    private Double longitude;
    private String address;
    private Integer showInExplore;
}

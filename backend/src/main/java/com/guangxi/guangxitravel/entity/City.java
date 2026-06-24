package com.guangxi.guangxitravel.entity;

import lombok.Data;

@Data
public class City {
    private Long id;
    private String name;
    private String province;
    private String description;
    private String image;
    private Integer spotCount;
}
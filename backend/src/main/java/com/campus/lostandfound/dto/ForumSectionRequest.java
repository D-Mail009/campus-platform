package com.campus.lostandfound.dto;

import lombok.Data;

@Data
public class ForumSectionRequest {
    private Long id;
    private String name;
    private String description;
    private String icon;
    private String color;
    private Integer sortOrder;
}

package com.campus.lostandfound.dto;

import lombok.Data;

@Data
public class ForumPostRequest {
    private Long id;
    private Long sectionId;
    private String title;
    private String content;
    private String images;
    private String tags;
}

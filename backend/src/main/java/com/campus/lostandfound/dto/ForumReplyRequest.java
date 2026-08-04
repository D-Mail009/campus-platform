package com.campus.lostandfound.dto;

import lombok.Data;

@Data
public class ForumReplyRequest {
    private Long id;
    private Long parentId;
    private String content;
    private String images;
}

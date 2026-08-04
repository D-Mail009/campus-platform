package com.campus.lostandfound.dto;

import lombok.Data;

@Data
public class ForumReportRequest {
    private String targetType;
    private Long targetId;
    private String reason;
    private String description;
    private String evidence;
}

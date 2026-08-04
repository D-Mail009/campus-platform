package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审核申诉请求 DTO
 */
@Data
public class ReviewRequest {

    @NotBlank(message = "审核状态不能为空")
    private String status;

    @Size(max = 500, message = "审核意见不能超过500字")
    private String comment;
}

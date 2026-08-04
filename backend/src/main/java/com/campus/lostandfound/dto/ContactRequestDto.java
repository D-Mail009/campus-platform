package com.campus.lostandfound.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 联系请求DTO
 */
@Data
public class ContactRequestDto {

    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @NotBlank(message = "留言不能为空")
    private String message;

    @NotBlank(message = "联系方式不能为空")
    private String contactInfo;

    private String itemDescription;
}
package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发表评论请求 DTO。
 */
@Data
public class CreateCommentRequest {

    /** 评论内容 */
    @NotBlank(message = "评论内容不能为空")
    private String content;

    /** 父评论ID（回复时使用，可选） */
    private Long parentId;
}

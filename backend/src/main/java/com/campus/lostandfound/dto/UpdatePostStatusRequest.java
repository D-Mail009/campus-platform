package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 更新物品信息状态请求 DTO。
 */
@Data
public class UpdatePostStatusRequest {

    @NotBlank(message = "状态不能为空")
    private String status;
}

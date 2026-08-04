package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建认领申请请求 DTO
 */
@Data
public class ClaimRequestDto {

    @NotNull(message = "物品ID不能为空")
    private Long postId;

    @NotBlank(message = "认领原因不能为空")
    @Size(max = 500, message = "认领原因不能超过500字")
    private String reason;

    @Size(max = 500, message = "身份证件信息不能超过500字")
    private String idCardImage;

    @Size(max = 100, message = "联系方式不能超过100字")
    private String contactMethod;
}

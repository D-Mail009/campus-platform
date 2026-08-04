package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建申诉请求 DTO
 */
@Data
public class CreditAppealRequest {

    @NotBlank(message = "申诉原因不能为空")
    @Size(max = 500, message = "申诉原因不能超过500字")
    private String reason;

    @Size(max = 1000, message = "证据材料不能超过1000字")
    private String evidence;
}

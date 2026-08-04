package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RejectPostRequest {

    @NotBlank(message = "拒绝原因不能为空")
    private String reason;
}

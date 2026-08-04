package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdjustCreditRequest {

    @NotNull(message = "积分变动值不能为空")
    private Integer delta;

    @NotBlank(message = "变动原因不能为空")
    private String reason;
}

package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 积分兑换请求 DTO
 */
@Data
public class ExchangeRequest {

    @NotNull(message = "商品ID不能为空")
    private Long goodsId;

    @NotBlank(message = "收货地址不能为空")
    private String address;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;
}

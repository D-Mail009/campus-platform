package com.campus.lostandfound.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 创建租赁订单请求
 */
@Data
public class CreateRentalOrderRequest {

    @NotNull(message = "物品ID不能为空")
    private Long itemId;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
}

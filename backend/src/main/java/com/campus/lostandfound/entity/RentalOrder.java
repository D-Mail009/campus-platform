package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 租赁订单实体
 */
@Data
@TableName("rental_order")
public class RentalOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物品ID */
    private Long itemId;

    /** 租借人ID */
    private Long renterId;

    /** 出租人ID */
    private Long ownerId;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 总天数 */
    private Integer totalDays;

    /** 总租金 */
    private BigDecimal totalRent;

    /** 押金 */
    private BigDecimal deposit;

    /** 状态: PENDING/PAID/ACTIVE/RETURNED/COMPLETED/CANCELLED */
    private String status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 支付时间 */
    private LocalDateTime paidAt;

    /** 归还时间 */
    private LocalDateTime returnedAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

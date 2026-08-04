package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 二手订单实体
 */
@Data
@TableName("second_hand_order")
public class SecondHandOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 商品ID */
    private Long itemId;

    /** 卖家ID */
    private Long sellerId;

    /** 买家ID */
    private Long buyerId;

    /** 成交价格 */
    private BigDecimal price;

    /** 状态: PENDING/PAID/SHIPPED/COMPLETED/CANCELLED */
    private String status;

    /** 收货地址 */
    private String shippingAddress;

    /** 收货人 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 物流单号 */
    private String trackingNo;

    /** 支付时间 */
    private LocalDateTime paidAt;

    /** 发货时间 */
    private LocalDateTime shippedAt;

    /** 完成时间 */
    private LocalDateTime completedAt;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

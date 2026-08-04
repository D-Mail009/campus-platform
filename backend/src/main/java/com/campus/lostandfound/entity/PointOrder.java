package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分订单实体类
 */
@Data
@TableName("point_order")
public class PointOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 商品ID */
    private Long goodsId;

    /** 消耗积分 */
    private Integer points;

    /** 状态：PENDING/SHIPPED/DELIVERED/COMPLETED/CANCELLED */
    private String status;

    /** 收货地址 */
    private String address;

    /** 收货人 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 快递单号 */
    private String expressNo;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

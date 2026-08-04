package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 租赁物品实体
 */
@Data
@TableName("rental_item")
public class RentalItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布者ID */
    private Long userId;

    /** 租赁标题 */
    private String title;

    /** 描述 */
    private String description;

    /** 类别 */
    private String category;

    /** 日租金 */
    private BigDecimal dailyPrice;

    /** 押金 */
    private BigDecimal deposit;

    /** 图片 */
    private String images;

    /** 状态: AVAILABLE/RENTED/MAINTENANCE */
    private String status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 物品信息实体类，对应 item_post 表。
 */
@Data
@TableName("item_post")
public class ItemPost {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布者ID */
    private Long userId;

    /** 信息类型: LOST / FOUND */
    private String type;

    /** 物品类别 */
    private String category;

    /** 物品名称 */
    private String itemName;

    /** 文字描述 */
    private String description;

    /** 地点 */
    private String location;

    /** 纬度 */
    private BigDecimal latitude;

    /** 经度 */
    private BigDecimal longitude;

    /** 颜色 */
    private String color;

    /** 尺寸（格式：长x宽x高，单位cm） */
    private String dimensions;

    /** 形状描述 */
    private String shape;

    /** 丢失/拾获时间 */
    private LocalDateTime eventTime;

    /** 悬赏金额 */
    private BigDecimal reward;

    /** 状态: PENDING / PUBLISHED / RESOLVED / REJECTED */
    private String status;

    /** 认领者ID（非表字段） */
    @TableField(exist = false)
    private Long claimantId;

    /** 认领时间（非表字段） */
    @TableField(exist = false)
    private LocalDateTime resolvedAt;

    /** 当前持有人ID（非表字段） */
    @TableField(exist = false)
    private Long currentHolderId;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 发布者名称（非表字段，用于管理端展示） */
    @TableField(exist = false)
    private String publisherName;
}

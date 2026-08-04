package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 联系请求实体类
 * 用于失物者联系拾物者
 */
@Data
@TableName("contact_request")
public class ContactRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的拾物帖子ID */
    private Long postId;

    /** 发起联系的用户ID（失物者） */
    private Long requesterId;

    /** 帖子发布者ID（拾物者） */
    private Long ownerId;

    /** 失物者的留言/说明 */
    private String message;

    /** 失物者提供的联系方式 */
    private String contactInfo;

    /** 物品特征描述（用于验证是失主） */
    private String itemDescription;

    /** 状态：PENDING（待处理）/ACCEPTED（已同意）/REJECTED（已拒绝） */
    private String status;

    /** 拒绝原因 */
    private String rejectReason;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 处理时间 */
    private LocalDateTime reviewedAt;
}
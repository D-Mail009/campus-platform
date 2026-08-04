package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物品认领申请实体类
 */
@Data
@TableName("claim_request")
public class ClaimRequest {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物品ID */
    private Long postId;

    /** 申请人ID */
    private Long requesterId;

    /** 认领原因 */
    private String reason;

    /** 身份证件图片 */
    private String idCardImage;

    /** 联系方式 */
    private String contactMethod;

    /** 状态：PENDING/APPROVED/REJECTED */
    private String status;

    /** 审核意见 */
    private String reviewComment;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 审核时间 */
    private LocalDateTime reviewedAt;
}

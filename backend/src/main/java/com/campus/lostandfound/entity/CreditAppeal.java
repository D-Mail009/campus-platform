package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 信用积分申诉实体类
 */
@Data
@TableName("credit_appeal")
public class CreditAppeal {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 申诉原因 */
    private String reason;

    /** 证据材料 */
    private String evidence;

    /** 状态：PENDING/APPROVED/REJECTED */
    private String status;

    /** 审核意见 */
    private String reviewComment;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 审核时间 */
    private LocalDateTime reviewedAt;
}

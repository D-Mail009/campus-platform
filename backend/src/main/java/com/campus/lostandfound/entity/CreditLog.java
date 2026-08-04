package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 信用积分日志实体类
 */
@Data
@TableName("credit_log")
public class CreditLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 积分变动数量（正数表示增加，负数表示减少） */
    private Integer amount;

    /** 变动原因 */
    private String reason;

    /** 变动后的总积分 */
    private Integer totalScore;

    /** 创建时间 */
    private LocalDateTime createdAt;

    public CreditLog() {
    }

    public CreditLog(Long userId, Integer amount, String reason) {
        this.userId = userId;
        this.amount = amount;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
    }
}

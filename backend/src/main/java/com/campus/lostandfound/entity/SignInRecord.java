package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到记录实体类
 */
@Data
@TableName("sign_in_record")
public class SignInRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 签到日期 */
    private LocalDate signDate;

    /** 奖励积分 */
    private Integer bonusPoints;

    /** 连续签到天数 */
    private Integer consecutiveDays;

    /** 创建时间 */
    private LocalDateTime createdAt;
}

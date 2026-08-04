package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应 user 表。
 */
@Data
@TableName("user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学号/工号 */
    private String studentId;

    /** BCrypt 加密密码 */
    private String password;

    /** 姓名 */
    private String name;

    /** 院系/单位 */
    private String department;

    /** 联系方式 */
    private String contact;

    /** 邮箱 */
    private String email;

    /** 信用积分，默认 100 */
    private Integer creditScore;

    /** 角色: USER / ADMIN */
    private String role;

    /** 账户状态: ACTIVE / DISABLED */
    private String status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}

package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 操作类型 */
    private String operation;

    /** 方法名 */
    private String method;

    /** 请求参数 */
    private String params;

    /** 返回结果 */
    private String result;

    /** IP地址 */
    private String ip;

    /** 用户代理 */
    private String userAgent;

    /** 创建时间 */
    private LocalDateTime createdAt;
}

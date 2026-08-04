package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 徽章实体类
 */
@Data
@TableName("badge")
public class Badge {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 徽章代码 */
    private String code;

    /** 徽章名称 */
    private String name;

    /** 徽章描述 */
    private String description;

    /** 徽章图标 */
    private String icon;

    /** 获取条件 */
    private String criteria;

    /** 创建时间 */
    private LocalDateTime createdAt;
}

package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评论实体类，对应 comment 表。
 */
@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联物品信息ID */
    private Long postId;

    /** 评论者ID */
    private Long userId;

    /** 父评论ID（回复） */
    private Long parentId;

    /** 评论内容 */
    private String content;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 评论者用户名（非数据库字段） */
    @TableField(exist = false)
    private String userName;
}

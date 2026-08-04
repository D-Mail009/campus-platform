package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物品图片实体类，对应 post_image 表。
 */
@Data
@TableName("post_image")
public class PostImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联物品信息ID */
    private Long postId;

    /** 图片存储路径 */
    private String imageUrl;

    /** 排序序号 */
    private Integer sortOrder;

    /** 图片识别结果 */
    private String recognitionResult;

    /** 创建时间 */
    private LocalDateTime createdAt;
}

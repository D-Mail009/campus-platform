package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("item_recognition")
public class ItemRecognition implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long postId;

    private String imageUrl;

    private String recognitionType;

    private String recognitionResult;

    private String category;

    private BigDecimal confidence;

    private Boolean processed;

    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime updateAt;
}

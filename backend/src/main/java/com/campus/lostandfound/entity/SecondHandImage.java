package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("second_hand_image")
public class SecondHandImage implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long itemId;

    private String imageUrl;

    private Integer sortOrder;

    private String recognitionResult;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}

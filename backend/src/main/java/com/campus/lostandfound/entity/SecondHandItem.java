package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("second_hand_item")
public class SecondHandItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String title;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private String category;

    @TableField(value = "`condition`")
    private String condition;

    private String tradeMode;

    private String location;

    private Integer viewCount;

    private Integer favoriteCount;

    private String status;

    private String rejectReason;

    private LocalDateTime publishedAt;

    private LocalDateTime soldAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String images;
}

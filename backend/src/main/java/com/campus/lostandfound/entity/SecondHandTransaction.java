package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("second_hand_transaction")
public class SecondHandTransaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long itemId;

    private Long buyerId;

    private Long sellerId;

    private BigDecimal price;

    private String status;

    private Boolean buyerConfirmed;

    private Boolean sellerConfirmed;

    private Integer buyerRating;

    private Integer sellerRating;

    private String buyerComment;

    private String sellerComment;

    private LocalDateTime confirmedAt;

    private LocalDateTime completedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

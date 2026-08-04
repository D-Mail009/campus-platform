package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("activity_registration")
public class ActivityRegistration implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long activityId;

    private Long userId;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registrationTime;

    private LocalDateTime checkInTime;

    private String checkInCode;

    private String remarks;

    private Long reviewedBy;

    private LocalDateTime reviewedAt;

    private String rejectReason;

    private LocalDateTime updatedAt;
}

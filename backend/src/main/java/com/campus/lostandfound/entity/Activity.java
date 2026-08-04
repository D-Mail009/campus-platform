package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("activity")
public class Activity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long organizerId;

    private String title;

    private String description;

    private String category;

    private String tags;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String location;

    private Integer maxParticipants;

    private Integer currentParticipants;

    private LocalDateTime registrationDeadline;

    private String status;

    private String coverImage;

    private String contactPhone;

    private String contactEmail;

    private String checkInCode;

    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String images;
}

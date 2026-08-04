package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("forum_moderator")
public class ForumModerator implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long sectionId;

    private Long userId;

    private String permissions;

    private Long appointedBy;

    private LocalDateTime appointedAt;

    private String status;
}

package com.campus.lostandfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("forum_post")
public class ForumPost implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long sectionId;

    private Long userId;

    @TableField(exist = false)
    private String userName;

    private String title;

    private String content;

    private String images;

    private String tags;

    private Integer viewCount;

    private Integer replyCount;

    private Integer likeCount;

    private Integer dislikeCount;

    private Integer favoriteCount;

    private Integer shareCount;

    private String status;

    private Boolean isTop;

    private Boolean isEssence;

    private String rejectReason;

    private LocalDateTime publishedAt;

    private LocalDateTime lastReplyTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

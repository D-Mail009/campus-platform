package com.campus.lostandfound.dto;

import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.PostImage;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品信息详情响应 DTO，包含图片、发布者信息和评论。
 */
@Data
public class PostDetailResponse {

    private Long id;
    private Long userId;
    private String type;
    private String category;
    private String itemName;
    private String description;
    private String location;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime eventTime;
    private BigDecimal reward;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 图片列表 */
    private List<PostImage> images;

    /** 发布者姓名 */
    private String publisherName;

    /** 发布者信用等级 */
    private String publisherCreditLevel;

    /** 评论列表 */
    private List<Comment> comments;

    public static PostDetailResponse fromPost(ItemPost post, List<PostImage> images,
                                               String publisherName, String publisherCreditLevel,
                                               List<Comment> comments) {
        PostDetailResponse response = new PostDetailResponse();
        response.setId(post.getId());
        response.setUserId(post.getUserId());
        response.setType(post.getType());
        response.setCategory(post.getCategory());
        response.setItemName(post.getItemName());
        response.setDescription(post.getDescription());
        response.setLocation(post.getLocation());
        response.setLatitude(post.getLatitude());
        response.setLongitude(post.getLongitude());
        response.setEventTime(post.getEventTime());
        response.setReward(post.getReward());
        response.setStatus(post.getStatus());
        response.setCreatedAt(post.getCreatedAt());
        response.setUpdatedAt(post.getUpdatedAt());
        response.setImages(images);
        response.setPublisherName(publisherName);
        response.setPublisherCreditLevel(publisherCreditLevel);
        response.setComments(comments);
        return response;
    }
}

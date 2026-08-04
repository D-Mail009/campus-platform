package com.campus.lostandfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.CreatePostRequest;
import com.campus.lostandfound.dto.PostDetailResponse;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.PostImage;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品信息服务接口。
 */
public interface PostService {

    /**
     * 发布物品信息。
     * 状态设为 PENDING，检查信用积分和发布限制。
     */
    ItemPost createPost(Long userId, CreatePostRequest request);

    /**
     * 上传物品图片（多图上传、本地存储）。
     */
    List<PostImage> uploadImages(Long userId, Long postId, MultipartFile[] files);

    /**
     * 更新物品信息状态（仅发布者可操作）。
     */
    ItemPost updatePostStatus(Long userId, Long postId, String status);

    /**
     * 分页查询已发布的物品信息列表，按创建时间倒序。
     */
    Page<ItemPost> listPosts(int page, int size);

    /**
     * 关键词搜索 + 高级筛选，仅返回已发布的物品信息，按创建时间倒序。
     */
    Page<ItemPost> searchPosts(String keyword, String type, String category, String location,
            LocalDateTime startTime, LocalDateTime endTime,
            int page, int size);

    /**
     * 获取物品信息详情，包含图片、发布者姓名、信用等级和评论列表。
     */
    PostDetailResponse getPostDetail(Long postId);
}

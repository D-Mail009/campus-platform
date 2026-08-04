package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.CreatePostRequest;
import com.campus.lostandfound.dto.PostDetailResponse;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.UpdatePostStatusRequest;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.PostImage;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.service.PostService;
import com.campus.lostandfound.service.RecognitionService;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.UserStatsService;
import com.campus.lostandfound.service.MatchingService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final UserStatsService userStatsService;
    private final RecognitionService recognitionService;
    private final NotificationService notificationService;
    private final MatchingService matchingService;
    private final ItemPostMapper itemPostMapper;

    public PostController(PostService postService, UserStatsService userStatsService,
            RecognitionService recognitionService, NotificationService notificationService,
            MatchingService matchingService, ItemPostMapper itemPostMapper) {
        this.postService = postService;
        this.userStatsService = userStatsService;
        this.recognitionService = recognitionService;
        this.notificationService = notificationService;
        this.matchingService = matchingService;
        this.itemPostMapper = itemPostMapper;
    }

    @PostMapping
    public Result<Map<String, Object>> createPost(@Valid @RequestBody CreatePostRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        ItemPost post = postService.createPost(userId, request);

        // 更新失物统计
        if ("LOST".equals(request.getType())) {
            userStatsService.updateUserLostStats(userId);
        }

        // 智能匹配
        List<ItemPost> matchedItems = List.of();
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            String firstImageUrl = request.getImages().get(0);
            matchedItems = recognitionService.findMatchedItems(firstImageUrl, request.getType());

            // 发送通知给匹配物品的发布者
            if (!matchedItems.isEmpty()) {
                for (ItemPost matchedItem : matchedItems) {
                    if (!matchedItem.getUserId().equals(userId)) {
                        String notificationContent = "您发布的【" + matchedItem.getItemName() +
                                "】与新发布的【" + post.getItemName() + "】匹配度较高，快去查看吧！";
                        notificationService.sendNotification(
                                matchedItem.getUserId(),
                                "ITEM_MATCH",
                                "物品匹配提醒",
                                notificationContent);
                    }
                }
            }

            // 如果是发布拾物，触发高匹配度通知
            if ("FOUND".equals(request.getType())) {
                recognitionService.matchFoundItem(post);
            }
        }

        // 智能匹配
        matchingService.processNewLostItem(post);

        // 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("post", post);
        result.put("matchedItems", matchedItems);

        return Result.success(result);
    }

    @PostMapping("/{id}/images")
    public Result<List<PostImage>> uploadImages(
            @PathVariable Long id,
            @RequestParam("files") MultipartFile[] files) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<PostImage> images = postService.uploadImages(userId, id, files);
        return Result.success(images);
    }

    @PutMapping("/{id}/status")
    public Result<ItemPost> updatePostStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePostStatusRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        ItemPost post = postService.updatePostStatus(userId, id, request.getStatus());
        return Result.success(post);
    }

    @GetMapping
    public Result<Page<ItemPost>> listPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ItemPost> result = postService.listPosts(page, size);
        return Result.success(result);
    }

    @GetMapping("/search")
    public Result<Page<ItemPost>> searchPosts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) String startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        // 转换日期
        LocalDateTime startTime = startDate != null ? LocalDate.parse(startDate).atStartOfDay() : null;
        LocalDateTime endTime = endDate != null ? LocalDate.parse(endDate).atTime(23, 59, 59) : null;

        Page<ItemPost> result = postService.searchPosts(keyword, type, category, location, startTime, endTime, page,
                size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<PostDetailResponse> getPostDetail(@PathVariable Long id) {
        PostDetailResponse detail = postService.getPostDetail(id);
        return Result.success(detail);
    }

    @GetMapping("/{id}/match-info")
    public Result<Map<String, Object>> getMatchInfo(@PathVariable Long id) {
        ItemPost post = itemPostMapper.selectById(id);
        if (post == null) {
            return Result.error(404, "物品不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("itemName", post.getItemName());
        result.put("type", post.getType());
        result.put("description", post.getDescription());

        return Result.success(result);
    }
}

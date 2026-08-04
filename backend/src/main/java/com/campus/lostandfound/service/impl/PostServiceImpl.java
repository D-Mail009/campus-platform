package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.config.UploadPathProvider;
import com.campus.lostandfound.dto.CreatePostRequest;
import com.campus.lostandfound.dto.GeoCodeResult;
import com.campus.lostandfound.dto.PostDetailResponse;
import com.campus.lostandfound.dto.UserProfileResponse;
import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.PostImage;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.ForbiddenException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.exception.TooManyRequestsException;
import com.campus.lostandfound.mapper.CommentMapper;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.PostImageMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.AmapService;
import com.campus.lostandfound.service.BaiduAIService;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.PostService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class PostServiceImpl implements PostService {

    private final ItemPostMapper itemPostMapper;
    private final PostImageMapper postImageMapper;
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final UploadPathProvider uploadPathProvider;
    private final BaiduAIService baiduAIService;
    private final CreditService creditService;
    private final AmapService amapService;

    @Value("${app.credit.low-threshold}")
    private int lowCreditThreshold;

    @Value("${app.credit.daily-post-limit-low-credit}")
    private int dailyPostLimitLowCredit;

    @Value("${app.file.allowed-types}")
    private String allowedTypes;

    @Value("${app.file.max-images-per-post}")
    private int maxImagesPerPost;

    public PostServiceImpl(ItemPostMapper itemPostMapper,
            PostImageMapper postImageMapper,
            UserMapper userMapper,
            CommentMapper commentMapper,
            UploadPathProvider uploadPathProvider,
            BaiduAIService baiduAIService,
            CreditService creditService,
            AmapService amapService) {
        this.itemPostMapper = itemPostMapper;
        this.postImageMapper = postImageMapper;
        this.userMapper = userMapper;
        this.commentMapper = commentMapper;
        this.uploadPathProvider = uploadPathProvider;
        this.baiduAIService = baiduAIService;
        this.creditService = creditService;
        this.amapService = amapService;
    }

    @Override
    public ItemPost createPost(Long userId, CreatePostRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new NotFoundException("用户不存在");
        }

        // 验证类型
        String type = request.getType() == null
                ? null
                : request.getType().trim().toUpperCase(Locale.ROOT);
        if (!"LOST".equals(type) && !"FOUND".equals(type)) {
            throw new BadRequestException("信息类型必须为 LOST 或 FOUND");
        }

        // 信用积分检查：低于阈值时限制每日发布数量
        if (user.getCreditScore() < lowCreditThreshold) {
            long todayCount = countTodayPosts(userId);
            if (todayCount >= dailyPostLimitLowCredit) {
                throw new TooManyRequestsException(
                        "您的信用积分较低，每日发布数量限制为" + dailyPostLimitLowCredit + "条");
            }
        }

        ItemPost post = new ItemPost();
        post.setUserId(userId);
        post.setType(type);
        post.setCategory(request.getCategory().trim());
        post.setItemName(request.getItemName().trim());
        post.setDescription(request.getDescription().trim());
        post.setLocation(request.getLocation().trim());
        post.setEventTime(request.getEventTime());
        BigDecimal reward = request.getReward();
        if (!"LOST".equals(type) || reward == null || reward.compareTo(BigDecimal.ZERO) <= 0) {
            reward = null;
        }
        post.setReward(reward);

        if (hasTrustedClientCoordinates(request)) {
            post.setLatitude(BigDecimal.valueOf(request.getLatitude()));
            post.setLongitude(BigDecimal.valueOf(request.getLongitude()));
        } else {
            GeoCodeResult geoCodeResult = amapService.geoCode(request.getLocation().trim());
            if (geoCodeResult.isSuccess()) {
                post.setLatitude(BigDecimal.valueOf(geoCodeResult.getLatitude()));
                post.setLongitude(BigDecimal.valueOf(geoCodeResult.getLongitude()));
            } else {
                post.setLatitude(BigDecimal.valueOf(33.635498));
                post.setLongitude(BigDecimal.valueOf(114.682419));
            }
        }

        boolean needsReview = creditService.needsReview(userId);
        post.setStatus(needsReview ? "PENDING" : "PUBLISHED");
        post.setCreatedAt(LocalDateTime.now());
        post.setUpdatedAt(LocalDateTime.now());

        itemPostMapper.insert(post);
        return post;
    }

    /**
     * 客户端在地图上点的经纬度可信时直接使用，避免「文字是一号楼、地理编码落在旁边绿地」等偏差。
     */
    private static boolean hasTrustedClientCoordinates(CreatePostRequest request) {
        Double lat = request.getLatitude();
        Double lng = request.getLongitude();
        if (lat == null || lng == null) {
            return false;
        }
        if (lat.isNaN() || lng.isNaN() || lat.isInfinite() || lng.isInfinite()) {
            return false;
        }
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            return false;
        }
        // 粗略中国大陆范围，过滤明显无效或恶意坐标
        return lat >= 3 && lat <= 54 && lng >= 73 && lng <= 136;
    }

    @Override
    public List<PostImage> uploadImages(Long userId, Long postId, MultipartFile[] files) {
        ItemPost post = itemPostMapper.selectById(postId);
        if (post == null) {
            throw new NotFoundException("物品信息不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new ForbiddenException("无权为他人的物品信息上传图片");
        }

        if (files == null || files.length == 0) {
            throw new BadRequestException("请选择要上传的图片");
        }

        long existingCount = postImageMapper.selectCount(
                new LambdaQueryWrapper<PostImage>().eq(PostImage::getPostId, postId));
        if (existingCount + files.length > maxImagesPerPost) {
            throw new BadRequestException("每条信息最多上传" + maxImagesPerPost + "张图片");
        }

        List<String> allowed = List.of(allowedTypes.split(",")).stream()
                .map(type -> type == null ? "" : type.trim().toLowerCase(Locale.ROOT))
                .map(type -> "image/jpg".equals(type) ? "image/jpeg" : type)
                .collect(Collectors.toList());
        for (MultipartFile file : files) {
            if (file.isEmpty()) {
                throw new BadRequestException("上传文件不能为空");
            }
            if (!isAllowedImageType(file, allowed)) {
                String fileType = file.getContentType() == null ? "未知类型" : file.getContentType();
                throw new BadRequestException("不支持的图片格式: " + fileType);
            }
        }

        Path uploadPath = uploadPathProvider.getUploadPath();

        List<PostImage> images = new ArrayList<>();
        int sortOrder = (int) existingCount;

        for (MultipartFile file : files) {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String storedFilename = UUID.randomUUID() + extension;
            Path filePath = uploadPath.resolve(storedFilename);

            try {
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                PostImage image = new PostImage();
                image.setPostId(postId);
                image.setImageUrl("/uploads/" + storedFilename);
                image.setSortOrder(sortOrder++);
                image.setRecognitionResult("识别中...");
                image.setCreatedAt(LocalDateTime.now());
                postImageMapper.insert(image);
                images.add(image);

                final Long imageId = image.getId();
                final Path savedPath = filePath;
                CompletableFuture.runAsync(() -> {
                    try {
                        byte[] imageBytes = Files.readAllBytes(savedPath);
                        String recognitionResult = baiduAIService.recognizeImageContent(imageBytes);
                        PostImage updateImage = postImageMapper.selectById(imageId);
                        if (updateImage != null) {
                            updateImage.setRecognitionResult(recognitionResult);
                            postImageMapper.updateById(updateImage);
                        }
                    } catch (Exception e) {
                        PostImage updateImage = postImageMapper.selectById(imageId);
                        if (updateImage != null) {
                            updateImage.setRecognitionResult("识别失败");
                            postImageMapper.updateById(updateImage);
                        }
                    }
                });
            } catch (IOException e) {
                throw new RuntimeException("文件保存失败", e);
            }
        }

        return images;
    }

    @Override
    @CacheEvict(value = "posts", allEntries = true)
    public ItemPost updatePostStatus(Long userId, Long postId, String status) {
        ItemPost post = itemPostMapper.selectById(postId);
        if (post == null) {
            throw new NotFoundException("物品信息不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new ForbiddenException("无权修改他人的物品信息状态");
        }

        // 用户只能将状态更新为 RESOLVED
        if (!"RESOLVED".equals(status)) {
            throw new BadRequestException("用户只能将状态更新为已解决(RESOLVED)");
        }

        post.setStatus(status);
        post.setUpdatedAt(LocalDateTime.now());
        itemPostMapper.updateById(post);
        return post;
    }

    @Override
    @Cacheable(value = "posts", key = "'list:' + #page + ':' + #size")
    public Page<ItemPost> listPosts(int page, int size) {
        Page<ItemPost> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ItemPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemPost::getStatus, "PUBLISHED")
                .orderByDesc(ItemPost::getCreatedAt);
        return itemPostMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Page<ItemPost> searchPosts(String keyword, String type, String category, String location,
            LocalDateTime startTime, LocalDateTime endTime,
            int page, int size) {
        Page<ItemPost> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ItemPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemPost::getStatus, "PUBLISHED");

        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                    .like(ItemPost::getItemName, keyword)
                    .or()
                    .like(ItemPost::getDescription, keyword));
        }
        if (type != null && !type.isBlank()) {
            wrapper.eq(ItemPost::getType, type);
        }
        if (category != null && !category.isBlank()) {
            wrapper.eq(ItemPost::getCategory, category);
        }
        if (location != null && !location.isBlank()) {
            wrapper.like(ItemPost::getLocation, location);
        }
        if (startTime != null) {
            wrapper.ge(ItemPost::getCreatedAt, startTime);
        }
        if (endTime != null) {
            wrapper.le(ItemPost::getCreatedAt, endTime);
        }

        wrapper.orderByDesc(ItemPost::getCreatedAt);
        return itemPostMapper.selectPage(pageParam, wrapper);
    }

    @Override
    @Cacheable(value = "items", key = "#postId")
    public PostDetailResponse getPostDetail(Long postId) {
        ItemPost post = itemPostMapper.selectById(postId);
        if (post == null) {
            throw new NotFoundException("物品信息不存在");
        }

        // 获取图片列表
        LambdaQueryWrapper<PostImage> imageWrapper = new LambdaQueryWrapper<>();
        imageWrapper.eq(PostImage::getPostId, postId)
                .orderByAsc(PostImage::getSortOrder);
        List<PostImage> images = postImageMapper.selectList(imageWrapper);

        // 获取发布者信息
        User publisher = userMapper.selectById(post.getUserId());
        String publisherName = publisher != null ? publisher.getName() : "未知用户";
        String publisherCreditLevel = publisher != null
                ? UserProfileResponse.calculateCreditLevel(publisher.getCreditScore())
                : "未知";

        // 获取评论列表
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(Comment::getPostId, postId)
                .orderByAsc(Comment::getCreatedAt);
        List<Comment> comments = commentMapper.selectList(commentWrapper);

        return PostDetailResponse.fromPost(post, images, publisherName, publisherCreditLevel, comments);
    }

    /**
     * 统计用户今日发布的物品信息数量。
     */
    private long countTodayPosts(Long userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        LambdaQueryWrapper<ItemPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemPost::getUserId, userId)
                .ge(ItemPost::getCreatedAt, startOfDay)
                .le(ItemPost::getCreatedAt, endOfDay);
        return itemPostMapper.selectCount(wrapper);
    }

    private boolean isAllowedImageType(MultipartFile file, List<String> allowed) {
        String contentType = file.getContentType();
        if (contentType != null) {
            String normalizedType = contentType.trim().toLowerCase(Locale.ROOT);
            if ("image/jpg".equals(normalizedType)) {
                normalizedType = "image/jpeg";
            }
            if (allowed.contains(normalizedType)) {
                return true;
            }
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return false;
        }
        String name = originalFilename.toLowerCase(Locale.ROOT);
        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return allowed.contains("image/jpeg");
        }
        if (name.endsWith(".png")) {
            return allowed.contains("image/png");
        }
        if (name.endsWith(".gif")) {
            return allowed.contains("image/gif");
        }
        if (name.endsWith(".webp")) {
            return allowed.contains("image/webp");
        }
        return false;
    }
}

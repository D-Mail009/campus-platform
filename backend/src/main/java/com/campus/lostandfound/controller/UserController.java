package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.UpdateProfileRequest;
import com.campus.lostandfound.dto.UserLostStats;
import com.campus.lostandfound.dto.UserProfileResponse;
import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.Notification;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.MatchingService;
import com.campus.lostandfound.service.RecommendationService;
import com.campus.lostandfound.service.UserService;
import com.campus.lostandfound.service.UserStatsService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserStatsService userStatsService;
    private final RecommendationService recommendationService;
    private final CreditService creditService;
    private final UserMapper userMapper;
    private final MatchingService matchingService;

    public UserController(UserService userService, UserStatsService userStatsService,
            RecommendationService recommendationService,
            CreditService creditService, UserMapper userMapper,
            MatchingService matchingService) {
        this.userService = userService;
        this.userStatsService = userStatsService;
        this.recommendationService = recommendationService;
        this.creditService = creditService;
        this.userMapper = userMapper;
        this.matchingService = matchingService;
    }

    @GetMapping("/profile")
    public Result<UserProfileResponse> getProfile() {
        Long userId = SecurityUtils.getCurrentUserId();
        UserProfileResponse profile = userService.getProfile(userId);
        return Result.success(profile);
    }

    @PutMapping("/profile")
    public Result<UserProfileResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserProfileResponse profile = userService.updateProfile(userId, request);
        return Result.success(profile);
    }

    @GetMapping("/my-posts")
    public Result<List<ItemPost>> getMyPosts(@RequestParam(required = false) String type) {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ItemPost> posts = userService.getMyPosts(userId, type);
        return Result.success(posts);
    }

    @GetMapping("/my-comments")
    public Result<List<Comment>> getMyComments() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Comment> comments = userService.getMyComments(userId);
        return Result.success(comments);
    }

    @GetMapping("/my-notifications")
    public Result<List<Notification>> getMyNotifications() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Notification> notifications = userService.getMyNotifications(userId);
        return Result.success(notifications);
    }

    @GetMapping("/lost-stats")
    public Result<UserLostStats> getLostStats() {
        Long userId = SecurityUtils.getCurrentUserId();
        UserLostStats stats = userStatsService.calculateUserLostStats(userId);
        String reminder = userStatsService.generateLostReminder(userId);
        stats.setReminder(reminder);
        return Result.success(stats);
    }

    @GetMapping("/recommended-items")
    public Result<List<ItemPost>> getRecommendedItems() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ItemPost> items = recommendationService.getRecommendedItems(userId);
        return Result.success(items);
    }

    @GetMapping("/credit-info")
    public Result<Map<String, Object>> getCreditInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error(404, "用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("creditScore", user.getCreditScore());
        result.put("levelName", creditService.getLevelName(user.getCreditScore()));
        result.put("needsReview", creditService.needsReview(userId));

        return Result.success(result);
    }

    @GetMapping("/my-matches")
    public Result<List<Map<String, Object>>> getMyMatches() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Map<String, Object>> matches = matchingService.getUserMatches(userId);
        return Result.success(matches);
    }
}

package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.*;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ========================================================================
    // Post management endpoints
    // ========================================================================

    @GetMapping("/posts/pending")
    public Result<List<ItemPost>> getPendingPosts() {
        List<ItemPost> posts = adminService.getPendingPosts();
        return Result.success(posts);
    }

    @PutMapping("/posts/{id}/approve")
    public Result<ItemPost> approvePost(@PathVariable Long id) {
        ItemPost post = adminService.approvePost(id);
        return Result.success(post);
    }

    @PutMapping("/posts/{id}/reject")
    public Result<ItemPost> rejectPost(@PathVariable Long id,
                                       @Valid @RequestBody RejectPostRequest request) {
        ItemPost post = adminService.rejectPost(id, request.getReason());
        return Result.success(post);
    }

    @DeleteMapping("/posts/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        adminService.deletePost(id);
        return Result.success(null);
    }

    // ========================================================================
    // User management endpoints
    // ========================================================================

    @GetMapping("/users")
    public Result<List<UserResponse>> getUserList() {
        List<User> users = adminService.getUserList();
        List<UserResponse> responses = users.stream()
                .map(UserResponse::fromUser)
                .toList();
        return Result.success(responses);
    }

    @GetMapping("/users/search")
    public Result<List<UserResponse>> searchUsers(@RequestParam String keyword) {
        List<User> users = adminService.searchUsers(keyword);
        List<UserResponse> responses = users.stream()
                .map(UserResponse::fromUser)
                .toList();
        return Result.success(responses);
    }

    @PutMapping("/users/{id}/status")
    public Result<UserResponse> updateUserStatus(@PathVariable Long id,
                                                  @Valid @RequestBody UpdateUserStatusRequest request) {
        User user;
        if ("DISABLED".equals(request.getStatus())) {
            user = adminService.disableUser(id);
        } else {
            user = adminService.enableUser(id);
        }
        return Result.success(UserResponse.fromUser(user));
    }

    @PutMapping("/users/{id}/credit")
    public Result<Void> adjustCredit(@PathVariable Long id,
                                     @Valid @RequestBody AdjustCreditRequest request) {
        adminService.adjustCredit(id, request.getDelta(), request.getReason());
        return Result.success(null);
    }

    @PutMapping("/users/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable Long id) {
        String tempPassword = adminService.resetPassword(id);
        return Result.success("密码已重置", tempPassword);
    }

    // ========================================================================
    // Announcement endpoint
    // ========================================================================

    @PostMapping("/announcements")
    public Result<Void> publishAnnouncement(@Valid @RequestBody AnnouncementRequest request) {
        adminService.publishAnnouncement(request.getTitle(), request.getContent());
        return Result.success(null);
    }

    // ========================================================================
    // Dashboard statistics
    // ========================================================================

    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        return Result.success(adminService.getDashboardStats());
    }

    // ========================================================================
    // All posts management
    // ========================================================================

    @GetMapping("/posts/all")
    public Result<List<ItemPost>> getAllPosts(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return Result.success(adminService.getAllPosts(type, status, category, keyword));
    }

    @PutMapping("/posts/{id}/status")
    public Result<ItemPost> updatePostStatus(@PathVariable Long id,
                                              @Valid @RequestBody UpdatePostStatusRequest request) {
        return Result.success(adminService.updatePostStatus(id, request.getStatus()));
    }

    // ========================================================================
    // Comment management
    // ========================================================================

    @GetMapping("/comments")
    public Result<List<Map<String, Object>>> getAllComments(
            @RequestParam(required = false) String keyword) {
        return Result.success(adminService.getAllComments(keyword));
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        adminService.deleteComment(id);
        return Result.success(null);
    }

    // ========================================================================
    // Lost-Found matching
    // ========================================================================

    @GetMapping("/matching")
    public Result<List<Map<String, Object>>> getMatchingPosts() {
        return Result.success(adminService.getMatchingPosts());
    }

    // ========================================================================
    // Category statistics
    // ========================================================================

    @GetMapping("/categories/stats")
    public Result<List<Map<String, Object>>> getCategoryStats() {
        return Result.success(adminService.getCategoryStats());
    }

    // ========================================================================
    // Trend statistics
    // ========================================================================

    @GetMapping("/dashboard/trend")
    public Result<Map<String, Object>> getTrendStats(@RequestParam(defaultValue = "7") int days) {
        return Result.success(adminService.getTrendStats(days));
    }
}

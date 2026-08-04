package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.ForumPostRequest;
import com.campus.lostandfound.dto.ForumReplyRequest;
import com.campus.lostandfound.dto.ForumReportRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.ForumPost;
import com.campus.lostandfound.entity.ForumReply;
import com.campus.lostandfound.service.ForumService;
import com.campus.lostandfound.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/forum")
public class ForumPostController {

    private static final Logger logger = LoggerFactory.getLogger(ForumPostController.class);

    @Autowired
    private ForumService forumService;

    @PostMapping("/post")
    public Result<Long> createPost(@RequestBody ForumPostRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long postId = forumService.createPost(userId, request);
        return Result.success(postId);
    }

    @GetMapping("/post")
    public Result<Page<ForumPost>> getPostList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long sectionId) {
        Page<ForumPost> posts = forumService.getPostList(page, size, sectionId);
        return Result.success(posts);
    }

    @GetMapping("/post/{id}")
    public Result<ForumPost> getPostById(@PathVariable Long id) {
        ForumPost post = forumService.getPostById(id);
        return Result.success(post);
    }

    @PutMapping("/post/{id}")
    public Result<Void> updatePost(@PathVariable Long id, @RequestBody ForumPostRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.updatePost(userId, id, request);
        return Result.success(null);
    }

    @DeleteMapping("/post/{id}")
    public Result<Void> deletePost(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.deletePost(userId, id);
        return Result.success(null);
    }

    @PostMapping("/post/{id}/like")
    public Result<Void> likePost(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.likePost(userId, id);
        return Result.success(null);
    }

    @DeleteMapping("/post/{id}/like")
    public Result<Void> unlikePost(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.unlikePost(userId, id);
        return Result.success(null);
    }

    @PostMapping("/post/{id}/favorite")
    public Result<Void> favoritePost(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.favoritePost(userId, id);
        return Result.success(null);
    }

    @DeleteMapping("/post/{id}/favorite")
    public Result<Void> unfavoritePost(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.unfavoritePost(userId, id);
        return Result.success(null);
    }

    @PostMapping("/post/{id}/report")
    public Result<Void> reportPost(@PathVariable Long id, @RequestBody ForumReportRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        request.setTargetType("POST");
        request.setTargetId(id);
        forumService.reportPost(userId, request);
        return Result.success(null);
    }

    @GetMapping("/section/{sectionId}/posts")
    public Result<Page<ForumPost>> getSectionPosts(
            @PathVariable Long sectionId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ForumPost> posts = forumService.getPostList(page, size, sectionId);
        return Result.success(posts);
    }

    @GetMapping("/post/{id}/replies")
    public Result<List<ForumReply>> getReplies(@PathVariable Long id) {
        List<ForumReply> replies = forumService.getRepliesByPostId(id);
        return Result.success(replies);
    }

    @PostMapping("/post/{id}/replies")
    public Result<Long> createReply(@PathVariable Long id, @RequestBody ForumReplyRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long replyId = forumService.createReply(userId, id, request);
        return Result.success(replyId);
    }
}

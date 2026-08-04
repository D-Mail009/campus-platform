package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.ForumPost;
import com.campus.lostandfound.entity.ForumReport;
import com.campus.lostandfound.service.ForumService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/forum")
public class AdminForumController {

    private static final Logger logger = LoggerFactory.getLogger(AdminForumController.class);

    @Autowired
    private ForumService forumService;

    @GetMapping("/post/pending")
    public Result<Page<ForumPost>> getPendingPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ForumPost> posts = forumService.getPendingPosts(page, size);
        return Result.success(posts);
    }

    @PutMapping("/post/{id}/approve")
    public Result<Void> approvePost(@PathVariable Long id) {
        forumService.approvePost(id);
        return Result.success(null);
    }

    @PutMapping("/post/{id}/reject")
    public Result<Void> rejectPost(@PathVariable Long id, @RequestParam String reason) {
        forumService.rejectPost(id, reason);
        return Result.success(null);
    }

    @PutMapping("/post/{id}/top")
    public Result<Void> topPost(@PathVariable Long id) {
        forumService.topPost(id);
        return Result.success(null);
    }

    @PutMapping("/post/{id}/essence")
    public Result<Void> essencePost(@PathVariable Long id) {
        forumService.essencePost(id);
        return Result.success(null);
    }

    @GetMapping("/report")
    public Result<Page<ForumReport>> getPendingReports(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<ForumReport> reports = forumService.getPendingReports(page, size);
        return Result.success(reports);
    }

    @PutMapping("/report/{id}")
    public Result<Void> handleReport(@PathVariable Long id, @RequestParam String result) {
        forumService.handleReport(id, result);
        return Result.success(null);
    }
}

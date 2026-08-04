package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
@RequestMapping("/api/forum/user")
public class ForumUserController {

    private static final Logger logger = LoggerFactory.getLogger(ForumUserController.class);

    @Autowired
    private ForumService forumService;

    @GetMapping("/posts")
    public Result<Page<ForumPost>> getMyPosts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<ForumPost> posts = forumService.getMyPosts(userId, page, size);
        return Result.success(posts);
    }

    @GetMapping("/replies")
    public Result<Page<ForumReply>> getMyReplies(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<ForumReply> replies = forumService.getMyReplies(userId, page, size);
        return Result.success(replies);
    }

    @GetMapping("/favorites")
    public Result<List<ForumPost>> getMyFavorites() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ForumPost> favorites = forumService.getMyFavorites(userId);
        return Result.success(favorites);
    }
}

package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.CreateCommentRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.service.CommentService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public Result<Comment> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CreateCommentRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Comment comment = commentService.createComment(userId, postId, request);
        return Result.success(comment);
    }

    @GetMapping
    public Result<List<Comment>> getComments(@PathVariable Long postId) {
        List<Comment> comments = commentService.getCommentsByPostId(postId);
        return Result.success(comments);
    }
}

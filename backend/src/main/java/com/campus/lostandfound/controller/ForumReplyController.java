package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.ForumReplyRequest;
import com.campus.lostandfound.dto.ForumReportRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.ForumService;
import com.campus.lostandfound.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/forum")
public class ForumReplyController {

    private static final Logger logger = LoggerFactory.getLogger(ForumReplyController.class);

    @Autowired
    private ForumService forumService;

    @PostMapping("/post/{postId}/reply")
    public Result<Long> createReply(@PathVariable Long postId, @RequestBody ForumReplyRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Long replyId = forumService.createReply(userId, postId, request);
        return Result.success(replyId);
    }

    @PutMapping("/reply/{id}")
    public Result<Void> updateReply(@PathVariable Long id, @RequestBody ForumReplyRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.updateReply(userId, id, request);
        return Result.success(null);
    }

    @DeleteMapping("/reply/{id}")
    public Result<Void> deleteReply(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.deleteReply(userId, id);
        return Result.success(null);
    }

    @PostMapping("/reply/{id}/like")
    public Result<Void> likeReply(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        forumService.likeReply(userId, id);
        return Result.success(null);
    }

    @PostMapping("/reply/{id}/report")
    public Result<Void> reportReply(@PathVariable Long id, @RequestBody ForumReportRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        request.setTargetType("REPLY");
        request.setTargetId(id);
        forumService.reportReply(userId, request);
        return Result.success(null);
    }
}

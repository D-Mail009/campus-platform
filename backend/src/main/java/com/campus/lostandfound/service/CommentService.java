package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.CreateCommentRequest;
import com.campus.lostandfound.entity.Comment;

import java.util.List;

/**
 * 评论服务接口。
 */
public interface CommentService {

    /**
     * 创建评论。
     * 空白校验、创建评论记录、触发通知（直接评论通知帖子发布者，回复通知被回复评论作者）。
     */
    Comment createComment(Long userId, Long postId, CreateCommentRequest request);

    /**
     * 获取某帖子的评论列表，按创建时间升序。
     */
    List<Comment> getCommentsByPostId(Long postId);
}

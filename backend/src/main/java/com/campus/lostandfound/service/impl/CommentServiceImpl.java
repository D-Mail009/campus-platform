package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.lostandfound.dto.CreateCommentRequest;
import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.CommentMapper;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.CommentService;
import com.campus.lostandfound.service.NotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final ItemPostMapper itemPostMapper;
    private final NotificationService notificationService;
    private final UserMapper userMapper;

    public CommentServiceImpl(CommentMapper commentMapper,
                              ItemPostMapper itemPostMapper,
                              NotificationService notificationService,
                              UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.itemPostMapper = itemPostMapper;
        this.notificationService = notificationService;
        this.userMapper = userMapper;
    }

    @Override
    public Comment createComment(Long userId, Long postId, CreateCommentRequest request) {
        // 空白校验（@NotBlank handles null/empty, but we also check trimmed whitespace-only strings）
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new BadRequestException("评论内容不能为空");
        }

        // 验证帖子存在
        ItemPost post = itemPostMapper.selectById(postId);
        if (post == null) {
            throw new NotFoundException("物品信息不存在");
        }

        // 如果是回复，验证父评论存在且属于同一帖子
        Long parentId = request.getParentId();
        Comment parentComment = null;
        if (parentId != null) {
            parentComment = commentMapper.selectById(parentId);
            if (parentComment == null) {
                throw new NotFoundException("被回复的评论不存在");
            }
            if (!parentComment.getPostId().equals(postId)) {
                throw new BadRequestException("被回复的评论不属于该帖子");
            }
        }

        // 创建评论
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(request.getContent());
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);

        // 获取当前用户信息并设置用户名
        User currentUser = userMapper.selectById(userId);
        if (currentUser != null) {
            comment.setUserName(currentUser.getName());
        }

        // 触发通知
        if (parentId != null && parentComment != null) {
            // 回复评论：通知被回复评论的作者
            if (!parentComment.getUserId().equals(userId)) {
                notificationService.sendNotification(parentComment.getUserId(), "REPLY",
                        "您的评论收到了新回复",
                        "有用户回复了您的评论：" + truncate(request.getContent(), 50));
            }
        } else {
            // 直接评论帖子：通知帖子发布者
            if (!post.getUserId().equals(userId)) {
                notificationService.sendNotification(post.getUserId(), "COMMENT",
                        "您的帖子收到了新评论",
                        "有用户评论了您的帖子「" + truncate(post.getItemName(), 20) + "」：" + truncate(request.getContent(), 50));
            }
        }

        return comment;
    }

    @Override
    public List<Comment> getCommentsByPostId(Long postId) {
        // 验证帖子存在
        ItemPost post = itemPostMapper.selectById(postId);
        if (post == null) {
            throw new NotFoundException("物品信息不存在");
        }

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getPostId, postId)
                .orderByAsc(Comment::getCreatedAt);
        List<Comment> comments = commentMapper.selectList(wrapper);

        // 批量获取用户信息并填充到每个评论
        if (!comments.isEmpty()) {
            // 收集所有需要查询的用户 ID
            List<Long> userIds = comments.stream()
                    .map(Comment::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            
            // 查询用户信息
            Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, user -> user));

            // 填充用户名称到每个评论
            for (Comment comment : comments) {
                User user = userMap.get(comment.getUserId());
                if (user != null) {
                    comment.setUserName(user.getName());
                }
            }
        }

        return comments;
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }
}

package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.lostandfound.dto.UpdateProfileRequest;
import com.campus.lostandfound.dto.UserProfileResponse;
import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.Notification;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.CommentMapper;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.NotificationMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.UserService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final ItemPostMapper itemPostMapper;
    private final CommentMapper commentMapper;
    private final NotificationMapper notificationMapper;

    public UserServiceImpl(UserMapper userMapper,
                           ItemPostMapper itemPostMapper,
                           CommentMapper commentMapper,
                           NotificationMapper notificationMapper) {
        this.userMapper = userMapper;
        this.itemPostMapper = itemPostMapper;
        this.commentMapper = commentMapper;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Cacheable(value = "users", key = "#userId")
    public UserProfileResponse getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new NotFoundException("用户不存在");
        }
        return UserProfileResponse.fromUser(user);
    }

    @Override
    @CacheEvict(value = "users", key = "#userId")
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new NotFoundException("用户不存在");
        }

        // 学号不可修改 - 只更新允许的字段
        user.setName(request.getName());
        user.setDepartment(request.getDepartment());
        user.setContact(request.getContact());
        user.setEmail(request.getEmail());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.updateById(user);

        return UserProfileResponse.fromUser(user);
    }

    @Override
    public List<ItemPost> getMyPosts(Long userId, String type) {
        LambdaQueryWrapper<ItemPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemPost::getUserId, userId);
        if (type != null && !type.isBlank()) {
            wrapper.eq(ItemPost::getType, type);
        }
        wrapper.orderByDesc(ItemPost::getCreatedAt);
        return itemPostMapper.selectList(wrapper);
    }

    @Override
    public List<Comment> getMyComments(Long userId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getUserId, userId);
        wrapper.orderByDesc(Comment::getCreatedAt);
        return commentMapper.selectList(wrapper);
    }

    @Override
    public List<Notification> getMyNotifications(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        wrapper.orderByDesc(Notification::getCreatedAt);
        return notificationMapper.selectList(wrapper);
    }
}

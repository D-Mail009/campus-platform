package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.UpdateProfileRequest;
import com.campus.lostandfound.dto.UserProfileResponse;
import com.campus.lostandfound.entity.Comment;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.Notification;

import java.util.List;

/**
 * 用户服务接口 - 个人中心相关功能。
 */
public interface UserService {

    /**
     * 获取用户个人资料（含信用等级）。
     */
    UserProfileResponse getProfile(Long userId);

    /**
     * 更新用户个人资料（学号不可修改）。
     */
    UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request);

    /**
     * 获取用户发布的物品信息列表。
     * @param type 可选过滤类型: LOST / FOUND，为 null 时返回全部
     */
    List<ItemPost> getMyPosts(Long userId, String type);

    /**
     * 获取用户发布的评论列表。
     */
    List<Comment> getMyComments(Long userId);

    /**
     * 获取用户的通知列表（按时间倒序）。
     */
    List<Notification> getMyNotifications(Long userId);
}

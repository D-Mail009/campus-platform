package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.Badge;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.entity.UserBadge;

import java.util.List;

/**
 * 徽章服务接口
 */
public interface BadgeService {

    /**
     * 检查并授予徽章
     */
    void checkAndAwardBadges(Long userId);

    /**
     * 获取用户徽章列表
     */
    List<UserBadge> getUserBadges(Long userId);

    /**
     * 获取所有徽章
     */
    List<Badge> getAllBadges();
}

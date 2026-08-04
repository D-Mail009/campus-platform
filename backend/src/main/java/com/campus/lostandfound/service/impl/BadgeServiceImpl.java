package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.Badge;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.entity.UserBadge;
import com.campus.lostandfound.mapper.BadgeMapper;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.UserBadgeMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.BadgeService;
import com.campus.lostandfound.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BadgeServiceImpl implements BadgeService {

    private static final Logger logger = LoggerFactory.getLogger(BadgeServiceImpl.class);

    @Autowired
    private BadgeMapper badgeMapper;

    @Autowired
    private UserBadgeMapper userBadgeMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void checkAndAwardBadges(Long userId) {
        logger.info("检查用户 {} 的徽章资格", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        List<Badge> allBadges = badgeMapper.selectAll();
        List<Long> userBadgeIds = userBadgeMapper.selectBadgeIdsByUserId(userId);

        for (Badge badge : allBadges) {
            if (userBadgeIds.contains(badge.getId())) {
                continue;
            }
            if (checkCriteria(badge.getCriteria(), userId)) {
                awardBadge(userId, badge);
            }
        }
    }

    private boolean checkCriteria(String criteria, Long userId) {
        if (criteria == null) {
            return false;
        }
        switch (criteria) {
            case "FIRST_POST":
                long postCount = itemPostMapper.selectCount(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.campus.lostandfound.entity.ItemPost>()
                                .eq(com.campus.lostandfound.entity.ItemPost::getUserId, userId));
                return postCount >= 1;
            case "POST_10":
                long count10 = itemPostMapper.selectCount(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.campus.lostandfound.entity.ItemPost>()
                                .eq(com.campus.lostandfound.entity.ItemPost::getUserId, userId));
                return count10 >= 10;
            case "RESOLVED_5":
                long resolvedCount = itemPostMapper.selectCount(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.campus.lostandfound.entity.ItemPost>()
                                .eq(com.campus.lostandfound.entity.ItemPost::getUserId, userId)
                                .eq(com.campus.lostandfound.entity.ItemPost::getStatus, "RESOLVED"));
                return resolvedCount >= 5;
            case "CREDIT_LEVEL_5":
                User user = userMapper.selectById(userId);
                return user != null && user.getCreditScore() != null && user.getCreditScore() >= 500;
            case "SIGN_IN_7":
                return hasConsecutiveSignIns(userId, 7);
            case "SIGN_IN_30":
                return hasConsecutiveSignIns(userId, 30);
            default:
                return false;
        }
    }

    private boolean hasConsecutiveSignIns(Long userId, int days) {
        return false;
    }

    @Override
    public List<UserBadge> getUserBadges(Long userId) {
        return userBadgeMapper.selectByUserId(userId);
    }

    @Override
    public List<Badge> getAllBadges() {
        return badgeMapper.selectAll();
    }

    private void awardBadge(Long userId, Badge badge) {
        UserBadge userBadge = new UserBadge();
        userBadge.setUserId(userId);
        userBadge.setBadgeId(badge.getId());
        userBadge.setEarnedAt(LocalDateTime.now());
        userBadgeMapper.insert(userBadge);

        notificationService.sendNotification(
                userId,
                "BADGE_EARNED",
                "获得新徽章",
                "恭喜获得【" + badge.getName() + "】徽章！");

        logger.info("用户 {} 获得徽章 {}", userId, badge.getName());
    }
}

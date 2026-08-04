package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.CreditLog;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.mapper.CreditLogMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 信用积分服务实现类
 */
@Service
public class CreditServiceImpl implements CreditService {

    private static final Logger logger = LoggerFactory.getLogger(CreditServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CreditLogMapper creditLogMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public void addCredit(Long userId, Integer amount, String reason) {
        logger.info("为用户 {} 增加 {} 积分，原因：{}", userId, amount, reason);

        User user = userMapper.selectById(userId);
        if (user == null) {
            logger.warn("用户 {} 不存在，无法增加积分", userId);
            return;
        }

        // 更新积分
        int currentScore = user.getCreditScore() != null ? user.getCreditScore() : 100;
        user.setCreditScore(currentScore + amount);
        userMapper.updateById(user);

        // 记录日志
        CreditLog log = new CreditLog(userId, amount, reason);
        log.setTotalScore(user.getCreditScore());
        creditLogMapper.insert(log);

        logger.info("用户 {} 积分更新为: {}", userId, user.getCreditScore());
    }

    @Override
    public void deductCredit(Long userId, Integer amount, String reason) {
        logger.info("为用户 {} 扣除 {} 积分，原因：{}", userId, amount, reason);

        User user = userMapper.selectById(userId);
        if (user == null) {
            logger.warn("用户 {} 不存在，无法扣除积分", userId);
            return;
        }

        // 更新积分
        int currentScore = user.getCreditScore() != null ? user.getCreditScore() : 100;
        int newScore = Math.max(0, currentScore - amount); // 积分不能为负数
        user.setCreditScore(newScore);
        userMapper.updateById(user);

        // 记录日志
        CreditLog log = new CreditLog(userId, -amount, reason);
        log.setTotalScore(user.getCreditScore());
        creditLogMapper.insert(log);
    }

    @Override
    public boolean needsReview(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return true; // 用户不存在，默认需要审核
        }

        Integer score = user.getCreditScore();
        return score == null || score < 200;
    }

    @Override
    public String getLevelName(Integer score) {
        if (score == null) {
            return "普通用户";
        }
        if (score <= 20) {
            return "普通用户";
        } else if (score <= 50) {
            return "铜牌用户";
        } else if (score <= 100) {
            return "银牌用户";
        } else if (score <= 200) {
            return "金牌用户";
        } else {
            return "钻石用户";
        }
    }

    @Override
    public void initializeCredit(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        // 如果信用积分未设置，初始化为100
        if (user.getCreditScore() == null) {
            user.setCreditScore(100);
            userMapper.updateById(user);
            logger.info("初始化用户 {} 信用信息：积分={}", userId, user.getCreditScore());
        }
    }

    @Override
    public void adjustCredit(Long userId, int points, String reason) {
        if (points > 0) {
            addCredit(userId, points, reason);
        } else if (points < 0) {
            deductCredit(userId, Math.abs(points), reason);
        }
    }
}

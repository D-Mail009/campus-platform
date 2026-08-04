package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.UserLostStats;

/**
 * 用户失物统计服务接口
 */
public interface UserStatsService {

    /**
     * 计算用户的失物统计信息
     */
    UserLostStats calculateUserLostStats(Long userId);

    /**
     * 检查用户的失物次数是否达到阈值
     */
    boolean checkLostThreshold(Long userId);

    /**
     * 生成失物提醒
     */
    String generateLostReminder(Long userId);

    /**
     * 更新用户失物统计信息并发送提醒
     */
    void updateUserLostStats(Long userId);
}

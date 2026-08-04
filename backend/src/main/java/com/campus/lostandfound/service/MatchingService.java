package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.ItemPost;

import java.util.List;
import java.util.Map;

/**
 * 智能匹配服务接口。
 */
public interface MatchingService {

    /**
     * 计算两个物品的匹配度。
     * 
     * @param lostItem  失物
     * @param foundItem 拾物
     * @return 匹配度（0-100）
     */
    int calculateMatchScore(ItemPost lostItem, ItemPost foundItem);

    /**
     * 为失物找到匹配的拾物。
     * 
     * @param lostItem 失物
     * @return 匹配的拾物列表，按匹配度排序
     */
    List<Map<String, Object>> findMatchesForLostItem(ItemPost lostItem);

    /**
     * 处理新发布的失物，查找匹配并发送通知。
     * 
     * @param lostItem 新发布的失物
     */
    void processNewLostItem(ItemPost lostItem);

    /**
     * 处理新发布的拾物，查找匹配并发送通知。
     * 
     * @param foundItem 新发布的拾物
     */
    void processNewFoundItem(ItemPost foundItem);

    /**
     * 获取用户的匹配结果。
     * 
     * @param userId 用户ID
     * @return 用户发布的物品的匹配结果列表
     */
    List<Map<String, Object>> getUserMatches(Long userId);
}
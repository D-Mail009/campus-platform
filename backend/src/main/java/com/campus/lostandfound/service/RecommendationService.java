package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.ItemPost;

import java.util.List;

/**
 * 智能推荐服务接口
 */
public interface RecommendationService {

    /**
     * 获取用户的失物推荐列表
     */
    List<ItemPost> getRecommendedItems(Long userId);

    /**
     * 向用户发送失物推荐通知
     */
    void recommendFoundItemsToUser(Long userId);
}

package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    private static final Logger logger = LoggerFactory.getLogger(RecommendationServiceImpl.class);

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public List<ItemPost> getRecommendedItems(Long userId) {
        logger.info("获取用户 {} 的失物推荐列表", userId);

        // 获取用户发布的失物
        QueryWrapper<ItemPost> lostWrapper = new QueryWrapper<>();
        lostWrapper.eq("user_id", userId)
                   .eq("type", "LOST")
                   .eq("status", "PUBLISHED")
                   .orderByDesc("created_at")
                   .last("LIMIT 10");
        List<ItemPost> userLostItems = itemPostMapper.selectList(lostWrapper);

        if (userLostItems.isEmpty()) {
            logger.info("用户 {} 没有发布过失物，返回空列表", userId);
            return List.of();
        }

        Set<ItemPost> recommendedSet = new HashSet<>();

        // 对每个失物搜索匹配的拾物
        for (ItemPost lostItem : userLostItems) {
            List<ItemPost> matchedFoundItems = searchMatchedFoundItems(lostItem);
            recommendedSet.addAll(matchedFoundItems);
        }

        // 排除用户自己发布的物品
        List<ItemPost> result = recommendedSet.stream()
                .filter(item -> !item.getUserId().equals(userId))
                .limit(10)
                .collect(Collectors.toList());

        logger.info("为用户 {} 推荐了 {} 个物品", userId, result.size());
        return result;
    }

    @Override
    public void recommendFoundItemsToUser(Long userId) {
        logger.info("为用户 {} 发送失物推荐通知", userId);

        // 获取用户发布的失物
        QueryWrapper<ItemPost> lostWrapper = new QueryWrapper<>();
        lostWrapper.eq("user_id", userId)
                   .eq("type", "LOST")
                   .eq("status", "PUBLISHED")
                   .orderByDesc("created_at")
                   .last("LIMIT 5");
        List<ItemPost> userLostItems = itemPostMapper.selectList(lostWrapper);

        for (ItemPost lostItem : userLostItems) {
            // 搜索匹配的拾物
            List<ItemPost> foundItems = searchMatchedFoundItems(lostItem);

            if (!foundItems.isEmpty()) {
                // 推送推荐通知
                String content = "我们为您找到了可能的【" + lostItem.getItemName() + "】，共发现"
                        + foundItems.size() + "条相似信息，快去查看吧！";
                notificationService.sendNotification(
                        userId,
                        "ITEM_RECOMMENDATION",
                        "失物推荐",
                        content
                );
            }
        }
    }

    /**
     * 搜索与失物匹配的拾物
     */
    private List<ItemPost> searchMatchedFoundItems(ItemPost lostItem) {
        QueryWrapper<ItemPost> wrapper = new QueryWrapper<>();
        wrapper.eq("type", "FOUND")
               .eq("status", "PUBLISHED")
               .and(w -> w
                       .like("item_name", lostItem.getItemName())
                       .or()
                       .like("description", lostItem.getItemName())
                       .or()
                       .like("category", lostItem.getCategory())
               )
               .orderByDesc("created_at")
               .last("LIMIT 3");

        return itemPostMapper.selectList(wrapper);
    }
}

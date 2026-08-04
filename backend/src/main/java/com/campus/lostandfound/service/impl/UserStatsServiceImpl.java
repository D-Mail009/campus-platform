package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.lostandfound.dto.UserLostStats;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.UserStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserStatsServiceImpl implements UserStatsService {

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NotificationService notificationService;

    private static final int LOST_COUNT_THRESHOLD = 3;

    @Override
    public UserLostStats calculateUserLostStats(Long userId) {
        LambdaQueryWrapper<ItemPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ItemPost::getUserId, userId)
                .eq(ItemPost::getType, "LOST")
                .orderByDesc(ItemPost::getCreatedAt);
        List<ItemPost> lostPosts = itemPostMapper.selectList(wrapper);

        int lostCount = lostPosts.size();

        Map<String, Integer> locationMap = new HashMap<>();
        Map<Integer, Integer> weekdayMap = new HashMap<>();

        for (ItemPost post : lostPosts) {
            String location = post.getLocation();
            if (location != null && !location.isEmpty()) {
                locationMap.put(location, locationMap.getOrDefault(location, 0) + 1);
            }

            LocalDateTime time = post.getCreatedAt();
            if (time != null) {
                int weekday = time.getDayOfWeek().getValue();
                weekdayMap.put(weekday, weekdayMap.getOrDefault(weekday, 0) + 1);
            }
        }

        List<Map.Entry<String, Integer>> sortedLocations = locationMap.entrySet().stream()
                .filter(e -> e.getValue() >= 2)
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toList());
        StringBuilder frequentLocations = new StringBuilder();
        for (Map.Entry<String, Integer> entry : sortedLocations) {
            frequentLocations.append(entry.getKey()).append("(").append(entry.getValue()).append("次), ");
        }

        String timePattern = "";
        if (!lostPosts.isEmpty()) {
            int thresholdCount = (int) Math.ceil(lostCount * 0.3);
            for (Map.Entry<Integer, Integer> entry : weekdayMap.entrySet()) {
                if (entry.getValue() >= thresholdCount) {
                    String weekdayName = getWeekdayName(entry.getKey());
                    timePattern = "您经常在" + weekdayName + "丢失物品，请特别注意。";
                    break;
                }
            }
        }

        UserLostStats stats = new UserLostStats();
        stats.setLostCount(lostCount);
        stats.setFrequentLocations(frequentLocations.toString());
        stats.setTimePattern(timePattern);
        return stats;
    }

    private String getWeekdayName(int weekday) {
        String[] names = { "", "周一", "周二", "周三", "周四", "周五", "周六", "周日" };
        return names[weekday];
    }

    @Override
    public boolean checkLostThreshold(Long userId) {
        UserLostStats stats = calculateUserLostStats(userId);
        return stats.getLostCount() >= LOST_COUNT_THRESHOLD;
    }

    @Override
    public String generateLostReminder(Long userId) {
        UserLostStats stats = calculateUserLostStats(userId);
        if (stats.getLostCount() >= LOST_COUNT_THRESHOLD) {
            StringBuilder reminder = new StringBuilder();
            reminder.append("您近期已经丢失了 ").append(stats.getLostCount()).append(" 件物品，请注意保管好您的个人物品。");
            if (stats.getFrequentLocations() != null && !stats.getFrequentLocations().isEmpty()) {
                reminder.append(" 您经常在以下地点丢失物品：").append(stats.getFrequentLocations());
            }
            if (stats.getTimePattern() != null && !stats.getTimePattern().isEmpty()) {
                reminder.append(" ").append(stats.getTimePattern());
            }
            return reminder.toString();
        }
        return null;
    }

    @Override
    public void updateUserLostStats(Long userId) {
        UserLostStats stats = calculateUserLostStats(userId);

        if (checkLostThreshold(userId)) {
            String reminder = generateLostReminder(userId);
            if (reminder != null) {
                notificationService.sendNotification(userId, "LOST_REMINDER",
                        "失物提醒", reminder);
            }
        }
    }
}

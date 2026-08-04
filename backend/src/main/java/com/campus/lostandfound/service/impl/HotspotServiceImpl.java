package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.service.HotspotService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 失物热点统计服务实现。
 */
@Service
public class HotspotServiceImpl implements HotspotService {

    private final ItemPostMapper itemPostMapper;

    public HotspotServiceImpl(ItemPostMapper itemPostMapper) {
        this.itemPostMapper = itemPostMapper;
    }

    @Override
    public List<Map<String, Object>> calculateHotspots(int days, Long userId) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);

        // 查询指定时间范围内的失物
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost>()
                .eq("type", "LOST")
                .eq("status", "PUBLISHED")
                .ge("created_at", startTime);

        // 如果指定了用户ID，则只统计该用户的失物
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }

        List<ItemPost> lostItems = itemPostMapper.selectList(queryWrapper);

        // 统计地点出现频率
        Map<String, Integer> locationCountMap = new HashMap<>();
        for (ItemPost item : lostItems) {
            if (item.getLocation() != null && !item.getLocation().isEmpty()) {
                String normalizedLocation = normalizeLocation(item.getLocation());
                locationCountMap.put(normalizedLocation, locationCountMap.getOrDefault(normalizedLocation, 0) + 1);
            }
        }

        // 转换为结果列表并排序
        List<Map<String, Object>> hotspots = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : locationCountMap.entrySet()) {
            Map<String, Object> hotspot = new HashMap<>();
            hotspot.put("location", entry.getKey());
            hotspot.put("count", entry.getValue());
            hotspot.put("riskLevel", calculateRiskLevel(entry.getKey()));
            hotspots.add(hotspot);
        }

        // 按丢失数量降序排序
        hotspots.sort((a, b) -> Integer.compare((Integer) b.get("count"), (Integer) a.get("count")));

        // 只返回前5个热点
        return hotspots.size() > 5 ? hotspots.subList(0, 5) : hotspots;
    }

    @Override
    public List<Map<String, Object>> calculateTimeDistribution(int days, Long userId) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);

        // 查询指定时间范围内的失物
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ItemPost>()
                .eq("type", "LOST")
                .eq("status", "PUBLISHED")
                .ge("created_at", startTime);

        // 如果指定了用户ID，则只统计该用户的失物
        if (userId != null) {
            queryWrapper.eq("user_id", userId);
        }

        List<ItemPost> lostItems = itemPostMapper.selectList(queryWrapper);

        // 按小时统计
        int[] hourCounts = new int[24];
        for (ItemPost item : lostItems) {
            if (item.getCreatedAt() != null) {
                int hour = item.getCreatedAt().getHour();
                hourCounts[hour]++;
            }
        }

        // 转换为结果列表
        List<Map<String, Object>> timeDistribution = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            Map<String, Object> timeSlot = new HashMap<>();
            timeSlot.put("hour", i);
            timeSlot.put("count", hourCounts[i]);
            timeDistribution.add(timeSlot);
        }

        return timeDistribution;
    }

    @Override
    public int calculateRiskLevel(String location) {
        if (location == null || location.isEmpty()) {
            return 0;
        }

        // 简单实现：基于地点名称的风险等级计算
        String normalizedLocation = normalizeLocation(location);

        // 高风险地点
        String[] highRiskLocations = { "图书馆", "教学楼", "操场", "食堂" };
        // 中风险地点
        String[] mediumRiskLocations = { "宿舍", "实验室", "体育馆", "校门口" };

        for (String highRisk : highRiskLocations) {
            if (normalizedLocation.contains(highRisk)) {
                return 80 + (int) (Math.random() * 20); // 80-100
            }
        }

        for (String mediumRisk : mediumRiskLocations) {
            if (normalizedLocation.contains(mediumRisk)) {
                return 50 + (int) (Math.random() * 30); // 50-80
            }
        }

        return 20 + (int) (Math.random() * 30); // 20-50
    }

    @Override
    public String normalizeLocation(String location) {
        if (location == null || location.isEmpty()) {
            return location;
        }

        // 地点归一化处理
        String normalized = location.replaceAll("\\s+", "").toLowerCase();

        // 常见地点同义词映射
        Map<String, String> locationMap = new HashMap<>();
        locationMap.put("图书馆", "图书馆");
        locationMap.put("图书楼", "图书馆");
        locationMap.put("图书室", "图书馆");
        locationMap.put("教学楼", "教学楼");
        locationMap.put("教学大楼", "教学楼");
        locationMap.put("教室", "教学楼");
        locationMap.put("操场", "操场");
        locationMap.put("运动场", "操场");
        locationMap.put("足球场", "操场");
        locationMap.put("篮球场", "操场");
        locationMap.put("食堂", "食堂");
        locationMap.put("餐厅", "食堂");
        locationMap.put("饭堂", "食堂");
        locationMap.put("宿舍", "宿舍");
        locationMap.put("寝室", "宿舍");
        locationMap.put("宿舍楼", "宿舍");
        locationMap.put("实验室", "实验室");
        locationMap.put("实验楼", "实验室");
        locationMap.put("体育馆", "体育馆");
        locationMap.put("健身房", "体育馆");
        locationMap.put("校门口", "校门口");
        locationMap.put("大门", "校门口");

        // 查找匹配的标准化地点
        for (Map.Entry<String, String> entry : locationMap.entrySet()) {
            if (normalized.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        return location; // 无法归一化时返回原始地点
    }
}
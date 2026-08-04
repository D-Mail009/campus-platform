package com.campus.lostandfound.service;

import java.util.List;
import java.util.Map;

/**
 * 失物热点统计服务接口。
 */
public interface HotspotService {

    /**
     * 计算失物热点地点。
     * 
     * @param days   统计天数
     * @param userId 用户ID，如果为null则统计所有失物
     * @return 热点地点列表，按丢失数量降序
     */
    List<Map<String, Object>> calculateHotspots(int days, Long userId);

    /**
     * 计算失物时间分布。
     * 
     * @param days   统计天数
     * @param userId 用户ID，如果为null则统计所有失物
     * @return 时间分布数据，按小时统计
     */
    List<Map<String, Object>> calculateTimeDistribution(int days, Long userId);

    /**
     * 计算地点风险等级。
     * 
     * @param location 地点名称
     * @return 风险等级（0-100）
     */
    int calculateRiskLevel(String location);

    /**
     * 归一化地点名称。
     * 
     * @param location 原始地点名称
     * @return 归一化后的地点名称
     */
    String normalizeLocation(String location);
}
package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.HotspotService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 失物热点统计控制器。
 */
@RestController
@RequestMapping("/api/hotspot")
public class HotspotController {

    private final HotspotService hotspotService;

    public HotspotController(HotspotService hotspotService) {
        this.hotspotService = hotspotService;
    }

    /**
     * 获取失物热点地点。
     * 
     * @param days   统计天数，默认30天
     * @param userId 用户ID，可选，为null时统计所有失物
     * @return 热点地点列表
     */
    @GetMapping("/hotspots")
    public Result<List<Map<String, Object>>> getHotspots(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(required = false) Long userId) {
        List<Map<String, Object>> hotspots = hotspotService.calculateHotspots(days, userId);
        return Result.success(hotspots);
    }

    /**
     * 获取失物时间分布。
     * 
     * @param days   统计天数，默认30天
     * @param userId 用户ID，可选，为null时统计所有失物
     * @return 时间分布数据
     */
    @GetMapping("/time-distribution")
    public Result<List<Map<String, Object>>> getTimeDistribution(
            @RequestParam(defaultValue = "30") int days,
            @RequestParam(required = false) Long userId) {
        List<Map<String, Object>> timeDistribution = hotspotService.calculateTimeDistribution(days, userId);
        return Result.success(timeDistribution);
    }

    /**
     * 获取地点风险等级。
     * 
     * @param location 地点名称
     * @return 风险等级
     */
    @GetMapping("/risk-level/{location}")
    public Result<Map<String, Object>> getRiskLevel(@PathVariable String location) {
        int riskLevel = hotspotService.calculateRiskLevel(location);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("location", location);
        result.put("riskLevel", riskLevel);
        result.put("riskLevelText", getRiskLevelText(riskLevel));
        return Result.success(result);
    }

    /**
     * 获取风险等级文本描述。
     * 
     * @param riskLevel 风险等级
     * @return 风险等级文本
     */
    private String getRiskLevelText(int riskLevel) {
        if (riskLevel >= 80) {
            return "高风险";
        } else if (riskLevel >= 50) {
            return "中风险";
        } else {
            return "低风险";
        }
    }
}
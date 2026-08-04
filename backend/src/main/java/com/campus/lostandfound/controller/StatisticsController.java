package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.LocationStatsDTO;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.mapper.ItemPostMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 统计数据控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final ItemPostMapper itemPostMapper;

    public StatisticsController(ItemPostMapper itemPostMapper) {
        this.itemPostMapper = itemPostMapper;
    }

    /**
     * 获取地点统计数据（精确坐标匹配）
     */
    @GetMapping("/location-stats")
    public Result<List<LocationStatsDTO>> getLocationStats() {
        List<LocationStatsDTO> stats = itemPostMapper.selectLocationStats();
        return Result.success(stats);
    }

    /**
     * 获取基于半径聚类的地点统计数据
     * @param radius 聚类半径（米），默认50米，范围20-200米
     */
    @GetMapping("/location-stats/cluster")
    public Result<List<LocationStatsDTO>> getLocationStatsWithCluster(
            @RequestParam(defaultValue = "50") Double radius) {
        if (radius < 20) {
            radius = 20.0;
        } else if (radius > 200) {
            radius = 200.0;
        }
        List<LocationStatsDTO> stats = itemPostMapper.selectLocationStatsWithRadius(radius);
        return Result.success(stats);
    }
}
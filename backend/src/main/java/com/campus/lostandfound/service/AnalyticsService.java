package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.PredictionResultDTO;

/**
 * 数据分析服务接口
 */
public interface AnalyticsService {

    /**
     * 预测下一阶段高发失物类型
     */
    PredictionResultDTO predictNextPeriod();

    /**
     * 获取失物类型趋势分析
     */
    PredictionResultDTO.TrendAnalysis getTrendAnalysis();

    /**
     * 获取季节性失物特征
     */
    PredictionResultDTO.SeasonalPatterns getSeasonalPatterns();
}

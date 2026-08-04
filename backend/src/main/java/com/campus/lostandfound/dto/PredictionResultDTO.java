package com.campus.lostandfound.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 失物预测结果DTO
 */
@Data
public class PredictionResultDTO {

    /** TOP预测列表 */
    private List<PredictionItem> topPredictions;

    /** 趋势分析数据 */
    private TrendAnalysis trendAnalysis;

    /** 季节性模式 */
    private SeasonalPatterns seasonalPatterns;

    @Data
    public static class PredictionItem {
        /** 物品类别 */
        private String category;
        /** 预测数量 */
        private BigDecimal prediction;
        /** 置信度 */
        private BigDecimal confidence;

        public PredictionItem(String category, BigDecimal prediction, BigDecimal confidence) {
            this.category = category;
            this.prediction = prediction;
            this.confidence = confidence;
        }

        public PredictionItem() {}
    }

    @Data
    public static class TrendAnalysis {
        /** 日期列表 */
        private List<String> dates;
        /** 历史数据 */
        private List<Integer> historical;
        /** 预测数据 */
        private List<Integer> prediction;
        /** 类别列表 */
        private List<String> categories;
    }

    @Data
    public static class SeasonalPatterns {
        /** 当前季节描述 */
        private String currentSeason;
        /** 季节系数 */
        private List<SeasonFactor> seasonFactors;
    }

    @Data
    public static class SeasonFactor {
        /** 类别 */
        private String category;
        /** 系数 */
        private BigDecimal factor;
        /** 描述 */
        private String description;

        public SeasonFactor(String category, BigDecimal factor, String description) {
            this.category = category;
            this.factor = factor;
            this.description = description;
        }

        public SeasonFactor() {}
    }
}

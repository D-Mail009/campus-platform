package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.dto.PredictionResultDTO;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.service.AnalyticsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据分析服务实现类
 */
@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ItemPostMapper itemPostMapper;

    public AnalyticsServiceImpl(ItemPostMapper itemPostMapper) {
        this.itemPostMapper = itemPostMapper;
    }

    @Override
    public PredictionResultDTO predictNextPeriod() {
        PredictionResultDTO result = new PredictionResultDTO();

        // 获取过去90天的数据
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(90);

        // 获取各类别的统计数据
        List<Map<String, Object>> categoryData = itemPostMapper.getCategoryStatsByPeriod(startDate, endDate);

        // 获取趋势数据用于计算增长率
        List<Map<String, Object>> trendData = itemPostMapper.getTrendData(startDate, endDate);

        // 计算季节系数
        Map<String, BigDecimal> seasonFactors = getSeasonFactors();

        // 计算总数
        int totalAllCount = 0;
        for (Map<String, Object> row : categoryData) {
            totalAllCount += ((Number) row.get("count")).intValue();
        }

        // 计算每个类别的预测概率
        List<PredictionResultDTO.PredictionItem> predictions = new ArrayList<>();
        for (Map<String, Object> row : categoryData) {
            String category = (String) row.get("category");
            int totalCount = ((Number) row.get("count")).intValue();

            // 计算基础概率（该类别的占比）
            BigDecimal baseProbability = totalAllCount > 0
                    ? new BigDecimal(totalCount)
                            .divide(new BigDecimal(totalAllCount), 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal("100"))
                    : BigDecimal.ZERO;

            // 计算增长率
            BigDecimal growthRate = calculateGrowthRate(category, trendData);

            // 获取季节系数
            BigDecimal seasonFactor = seasonFactors.getOrDefault(category, new BigDecimal("1.0"));

            // 计算预测概率（综合多种因素，直接取整）
            double probValue = baseProbability.doubleValue() 
                    * (1 + growthRate.doubleValue()) 
                    * seasonFactor.doubleValue();
            int predictionInt = (int) Math.round(probValue);
            
            // 确保概率在合理范围内（至少1%，最多100%）
            if (predictionInt > 100) {
                predictionInt = 100;
            }
            if (predictionInt <= 0 && totalCount > 0) {
                predictionInt = 1;
            }
            BigDecimal prediction = new BigDecimal(predictionInt);

            // 计算置信度
            BigDecimal confidence = calculateConfidence(totalCount, trendData, category);

            predictions.add(new PredictionResultDTO.PredictionItem(category, prediction, confidence));
        }

        // 按预测值排序，取TOP3
        predictions.sort((a, b) -> b.getPrediction().compareTo(a.getPrediction()));
        List<PredictionResultDTO.PredictionItem> topPredictions = predictions.size() > 3
                ? predictions.subList(0, 3)
                : predictions;

        result.setTopPredictions(topPredictions);
        result.setTrendAnalysis(getTrendAnalysis());
        result.setSeasonalPatterns(getSeasonalPatterns());

        return result;
    }

    @Override
    public PredictionResultDTO.TrendAnalysis getTrendAnalysis() {
        PredictionResultDTO.TrendAnalysis result = new PredictionResultDTO.TrendAnalysis();

        // 获取过去30天的数据
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusDays(30);
        List<Map<String, Object>> trendData = itemPostMapper.getTrendData(startDate, endDate);

        // 生成日期列表
        List<String> dates = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 29; i >= 0; i--) {
            dates.add(endDate.minusDays(i).format(formatter));
        }

        // 获取主要类别
        Set<String> categories = trendData.stream()
                .map(row -> (String) row.get("category"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 这里简化处理，只取总量的历史和预测
        List<Integer> historical = new ArrayList<>();
        List<Integer> prediction = new ArrayList<>();

        // 初始化历史数据
        for (int i = 0; i < 30; i++) {
            historical.add(0);
        }

        // 填充历史数据
        for (Map<String, Object> row : trendData) {
            String dateStr = row.get("date").toString();
            LocalDate rowDate = LocalDate.parse(dateStr);
            int daysDiff = (int) (endDate.toLocalDate().toEpochDay() - rowDate.toEpochDay());
            if (daysDiff >= 0 && daysDiff < 30) {
                int index = 29 - daysDiff;
                int count = ((Number) row.get("count")).intValue();
                historical.set(index, historical.get(index) + count);
            }
        }

        // 简单预测：未来7天用过去7天的平均值
        int last7DaysSum = 0;
        for (int i = 23; i < 30; i++) {
            last7DaysSum += historical.get(i);
        }
        int avg = last7DaysSum / 7;
        for (int i = 0; i < 7; i++) {
            prediction.add(avg);
        }

        // 补充预测日期
        for (int i = 1; i <= 7; i++) {
            dates.add(endDate.plusDays(i).format(formatter));
        }

        result.setDates(dates);
        result.setHistorical(historical);
        result.setPrediction(prediction);
        result.setCategories(new ArrayList<>(categories));

        return result;
    }

    @Override
    public PredictionResultDTO.SeasonalPatterns getSeasonalPatterns() {
        PredictionResultDTO.SeasonalPatterns result = new PredictionResultDTO.SeasonalPatterns();

        // 判断当前季节
        String currentSeason = determineCurrentSeason();
        result.setCurrentSeason(currentSeason);

        // 生成季节系数
        List<PredictionResultDTO.SeasonFactor> factors = new ArrayList<>();
        Map<String, BigDecimal> seasonFactors = getSeasonFactors();

        for (Map.Entry<String, BigDecimal> entry : seasonFactors.entrySet()) {
            String description = getSeasonDescription(entry.getKey());
            factors.add(new PredictionResultDTO.SeasonFactor(
                    entry.getKey(),
                    entry.getValue(),
                    description
            ));
        }

        result.setSeasonFactors(factors);
        return result;
    }

    /**
     * 计算增长率
     */
    private BigDecimal calculateGrowthRate(String category, List<Map<String, Object>> trendData) {
        // 简化处理：检查最近2周 vs 前2周
        LocalDateTime now = LocalDateTime.now();
        int firstHalfCount = 0;
        int secondHalfCount = 0;

        for (Map<String, Object> row : trendData) {
            String rowCategory = (String) row.get("category");
            if (!category.equals(rowCategory)) continue;

            String dateStr = row.get("date").toString();
            LocalDate rowDate = LocalDate.parse(dateStr);
            long daysDiff = (now.toLocalDate().toEpochDay() - rowDate.toEpochDay());

            int count = ((Number) row.get("count")).intValue();
            if (daysDiff <= 7) {
                secondHalfCount += count;
            } else if (daysDiff <= 14) {
                firstHalfCount += count;
            }
        }

        if (firstHalfCount == 0) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(secondHalfCount - firstHalfCount)
                .divide(new BigDecimal(firstHalfCount), 2, RoundingMode.HALF_UP);
    }

    /**
     * 计算置信度
     */
    private BigDecimal calculateConfidence(int totalCount, List<Map<String, Object>> trendData, String category) {
        // 基于数据量和波动性计算置信度
        if (totalCount >= 30) {
            return new BigDecimal("0.85");
        } else if (totalCount >= 15) {
            return new BigDecimal("0.75");
        } else {
            return new BigDecimal("0.60");
        }
    }

    /**
     * 获取季节系数
     */
    private Map<String, BigDecimal> getSeasonFactors() {
        Map<String, BigDecimal> factors = new HashMap<>();
        Month month = LocalDate.now().getMonth();

        // 判断是否在考试周或开学季（简化处理）
        boolean isExamPeriod = month == Month.JANUARY || month == Month.JUNE || month == Month.JULY;
        boolean isStartOfSemester = month == Month.FEBRUARY || month == Month.SEPTEMBER;
        boolean isGraduationSeason = month == Month.JUNE;

        // 默认系数
        factors.put("电子产品", new BigDecimal("1.2"));
        factors.put("钥匙", new BigDecimal("1.1"));
        factors.put("证件", new BigDecimal("1.0"));
        factors.put("书籍", new BigDecimal("1.0"));
        factors.put("生活用品", new BigDecimal("1.0"));
        factors.put("文具", new BigDecimal("1.0"));

        if (isExamPeriod) {
            factors.put("证件", new BigDecimal("1.8"));
            factors.put("文具", new BigDecimal("1.8"));
            factors.put("电子产品", new BigDecimal("1.5"));
        } else if (isStartOfSemester) {
            factors.put("生活用品", new BigDecimal("1.5"));
            factors.put("书籍", new BigDecimal("1.4"));
            factors.put("证件", new BigDecimal("1.5"));
        } else if (isGraduationSeason) {
            factors.put("书籍", new BigDecimal("1.4"));
            factors.put("生活用品", new BigDecimal("1.4"));
            factors.put("证件", new BigDecimal("1.4"));
        }

        return factors;
    }

    /**
     * 判断当前季节描述
     */
    private String determineCurrentSeason() {
        Month month = LocalDate.now().getMonth();
        int dayOfMonth = LocalDate.now().getDayOfMonth();

        if ((month == Month.JANUARY && dayOfMonth >= 1) || (month == Month.JUNE && dayOfMonth <= 30) || month == Month.JULY) {
            return "考试季";
        } else if (month == Month.FEBRUARY || month == Month.SEPTEMBER) {
            return "开学季";
        } else if (month == Month.JUNE) {
            return "毕业季";
        } else {
            return "学期中";
        }
    }

    /**
     * 获取季节描述
     */
    private String getSeasonDescription(String category) {
        return switch (category) {
            case "证件" -> "考试季和开学季容易丢失";
            case "电子产品" -> "平时丢失率较高";
            case "钥匙" -> "食堂、图书馆等场所容易遗落";
            case "书籍" -> "开学季和毕业季流动性大";
            case "生活用品" -> "开学季易丢失";
            case "文具" -> "考试季需求大，易丢失";
            default -> "常规物品";
        };
    }
}

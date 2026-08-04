package com.campus.lostandfound.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 数据大屏数据 DTO
 */
@Data
public class DashboardData {

    /** 今日发布数 */
    private Integer todayPosts;

    /** 今日找回数 */
    private Integer todayResolved;

    /** 今日新用户 */
    private Integer todayNewUsers;

    /** 总发布数 */
    private Integer totalPosts;

    /** 总找回数 */
    private Integer totalResolved;

    /** 总用户数 */
    private Integer totalUsers;

    /** 活跃用户数 */
    private Integer activeUsers;

    /** 找回率 */
    private Double resolutionRate;

    /** 本周趋势数据 */
    private List<WeekTrendItem> weekTrend;

    /** 分类统计 */
    private List<CategoryStat> categoryStats;

    /** 地点统计 */
    private List<LocationStat> locationStats;

    @Data
    public static class WeekTrendItem {
        private String date;
        private Integer lostCount;
        private Integer foundCount;
    }

    @Data
    public static class CategoryStat {
        private String category;
        private Integer count;
    }

    @Data
    public static class LocationStat {
        private String location;
        private Integer count;
    }
}

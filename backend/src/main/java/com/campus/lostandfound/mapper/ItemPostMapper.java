package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.dto.LocationStatsDTO;
import com.campus.lostandfound.entity.ItemPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 物品信息 Mapper 接口。
 */
@Mapper
public interface ItemPostMapper extends BaseMapper<ItemPost> {

        /**
         * 根据关键词搜索物品
         */
        List<ItemPost> searchByKeywords(@Param("keywords") List<String> keywords);

        /**
         * 获取今日发布数
         */
        @Select("SELECT COUNT(*) FROM item_post WHERE DATE(created_at) = CURDATE()")
        int countTodayPosts();

        /**
         * 获取今日找回数
         */
        @Select("SELECT COUNT(*) FROM item_post WHERE status = 'RESOLVED' AND DATE(updated_at) = CURDATE()")
        int countTodayResolved();

        /**
         * 获取总发布数
         */
        @Select("SELECT COUNT(*) FROM item_post")
        int countAllPosts();

        /**
         * 获取总找回数
         */
        @Select("SELECT COUNT(*) FROM item_post WHERE status = 'RESOLVED'")
        int countResolved();

        /**
         * 获取本周趋势数据
         */
        @Select("SELECT DATE(created_at) as date, " +
                        "SUM(CASE WHEN type = 'LOST' THEN 1 ELSE 0 END) as lostCount, " +
                        "SUM(CASE WHEN type = 'FOUND' THEN 1 ELSE 0 END) as foundCount " +
                        "FROM item_post WHERE created_at >= #{startDate} AND created_at <= #{endDate} " +
                        "GROUP BY DATE(created_at) ORDER BY date")
        List<Map<String, Object>> getWeekTrend(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        /**
         * 获取分类统计
         */
        @Select("SELECT category as category, COUNT(*) as count FROM item_post " +
                        "WHERE category IS NOT NULL AND category != '' " +
                        "GROUP BY category ORDER BY count DESC LIMIT 10")
        List<Map<String, Object>> getCategoryStats();

        /**
         * 获取地点统计
         */
        @Select("SELECT location as location, COUNT(*) as count FROM item_post " +
                        "WHERE location IS NOT NULL AND location != '' " +
                        "GROUP BY location ORDER BY count DESC LIMIT 10")
        List<Map<String, Object>> getLocationStats();

        /**
         * 获取指定时间段内按类别和日期的统计数据
         */
        @Select("SELECT DATE(created_at) as date, category, COUNT(*) as count " +
                        "FROM item_post WHERE created_at >= #{startDate} AND created_at <= #{endDate} " +
                        "AND category IS NOT NULL AND category != '' " +
                        "GROUP BY DATE(created_at), category ORDER BY date")
        List<Map<String, Object>> getTrendData(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        /**
         * 获取指定时间段内按类别的统计数据
         */
        @Select("SELECT category, COUNT(*) as count FROM item_post " +
                        "WHERE created_at >= #{startDate} AND created_at <= #{endDate} " +
                        "AND category IS NOT NULL AND category != '' " +
                        "GROUP BY category ORDER BY count DESC")
        List<Map<String, Object>> getCategoryStatsByPeriod(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        /**
         * 获取带经纬度的地点统计数据（用于地图展示）
         */
        @Select("SELECT location, latitude, longitude, COUNT(*) as count, " +
                        "SUM(CASE WHEN type = 'LOST' THEN 1 ELSE 0 END) as lostCount, " +
                        "SUM(CASE WHEN type = 'FOUND' THEN 1 ELSE 0 END) as foundCount " +
                        "FROM item_post " +
                        "WHERE status = 'PUBLISHED' AND latitude IS NOT NULL AND longitude IS NOT NULL " +
                        "GROUP BY location, latitude, longitude ORDER BY count DESC")
        List<LocationStatsDTO> selectLocationStats();

        /**
         * 获取基于半径聚类的地点统计数据（用于地图展示）
         * 
         * @param radius 聚类半径（米），默认50米
         */
        @Select("SELECT " +
                        "    ROUND(AVG(p.latitude), 7) as latitude, " +
                        "    ROUND(AVG(p.longitude), 7) as longitude, " +
                        "    COUNT(*) as count, " +
                        "    SUM(CASE WHEN p.type = 'LOST' THEN 1 ELSE 0 END) as lostCount, " +
                        "    SUM(CASE WHEN p.type = 'FOUND' THEN 1 ELSE 0 END) as foundCount, " +
                        "    GROUP_CONCAT(DISTINCT p.location SEPARATOR '; ') as location " +
                        "FROM item_post p " +
                        "WHERE status = 'PUBLISHED' AND latitude IS NOT NULL AND longitude IS NOT NULL " +
                        "GROUP BY ROUND(p.latitude * 111111.0 / #{radius}), ROUND(p.longitude * 111111.0 / #{radius}) "
                        +
                        "ORDER BY count DESC")
        List<LocationStatsDTO> selectLocationStatsWithRadius(@Param("radius") Double radius);
}

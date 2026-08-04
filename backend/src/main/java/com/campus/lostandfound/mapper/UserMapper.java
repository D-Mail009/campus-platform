package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.dto.CreditLeaderboard;
import com.campus.lostandfound.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户 Mapper 接口。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

        /**
         * 获取信用积分总榜
         */
        @Select("SELECT u.id as userId, u.name, u.credit_score as credit " +
                        "FROM user u WHERE u.role = 'USER' AND u.status = 'ACTIVE' " +
                        "ORDER BY u.credit_score DESC LIMIT 100")
        List<CreditLeaderboard> getTopUsersByCredit();

        /**
         * 获取用户总数
         */
        @Select("SELECT COUNT(*) FROM user WHERE role = 'USER' AND status = 'ACTIVE'")
        long countActiveUsers();

        /**
         * 获取今日新增用户数
         */
        @Select("SELECT COUNT(*) FROM user WHERE role = 'USER' AND DATE(created_at) = CURDATE()")
        int countTodayUsers();

        /**
         * 获取活跃用户数（7天内有活动）
         */
        @Select("SELECT COUNT(DISTINCT u.id) FROM user u " +
                        "JOIN item_post ip ON u.id = ip.user_id " +
                        "WHERE u.role = 'USER' AND u.status = 'ACTIVE' " +
                        "AND ip.created_at >= #{startDate}")
        int countRecentActiveUsers(@Param("startDate") LocalDateTime startDate);

        /**
         * 获取最新的学号（以2026开头）
         */
        @Select("SELECT student_id FROM user WHERE student_id LIKE '2026%' ORDER BY student_id DESC LIMIT 1")
        String getLatestStudentId();
}

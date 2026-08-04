package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.dto.CreditLeaderboard;
import com.campus.lostandfound.entity.CreditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 信用积分日志 Mapper 接口
 */
@Mapper
public interface CreditLogMapper extends BaseMapper<CreditLog> {

    /**
     * 获取本周积分排行
     */
    @Select("SELECT l.user_id as userId, u.name, u.avatar, u.credit_score as credit, " +
            "SUM(l.amount) as `change`, u.credit_level as level " +
            "FROM credit_log l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE l.created_at >= #{weekStart} AND l.amount > 0 AND u.role = 'USER' " +
            "GROUP BY l.user_id, u.name, u.avatar, u.credit_score, u.credit_level " +
            "ORDER BY `change` DESC LIMIT 100")
    List<CreditLeaderboard> getTopUsersThisWeek(@Param("weekStart") LocalDateTime weekStart);

    /**
     * 获取本月积分排行
     */
    @Select("SELECT l.user_id as userId, u.name, u.avatar, u.credit_score as credit, " +
            "SUM(l.amount) as `change`, u.credit_level as level " +
            "FROM credit_log l " +
            "JOIN user u ON l.user_id = u.id " +
            "WHERE l.created_at >= #{monthStart} AND l.amount > 0 AND u.role = 'USER' " +
            "GROUP BY l.user_id, u.name, u.avatar, u.credit_score, u.credit_level " +
            "ORDER BY `change` DESC LIMIT 100")
    List<CreditLeaderboard> getTopUsersThisMonth(@Param("monthStart") LocalDateTime monthStart);
}

package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.UserBadge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户徽章 Mapper 接口
 */
@Mapper
public interface UserBadgeMapper extends BaseMapper<UserBadge> {

    @Select("SELECT badge_id FROM user_badge WHERE user_id = #{userId}")
    List<Long> selectBadgeIdsByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM user_badge WHERE user_id = #{userId} ORDER BY earned_at DESC")
    List<UserBadge> selectByUserId(@Param("userId") Long userId);
}

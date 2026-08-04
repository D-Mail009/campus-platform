package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.PointOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 积分订单 Mapper 接口
 */
@Mapper
public interface PointOrderMapper extends BaseMapper<PointOrder> {

    @Select("SELECT * FROM point_order WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<PointOrder> selectByUserId(@Param("userId") Long userId);
}

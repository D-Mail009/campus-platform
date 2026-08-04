package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.SecondHandOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 二手订单 Mapper
 */
@Mapper
public interface SecondHandOrderMapper extends BaseMapper<SecondHandOrder> {

    @Select("SELECT * FROM second_hand_order WHERE buyer_id = #{userId} ORDER BY created_at DESC")
    List<SecondHandOrder> selectByBuyerId(@Param("userId") Long userId);

    @Select("SELECT * FROM second_hand_order WHERE seller_id = #{userId} ORDER BY created_at DESC")
    List<SecondHandOrder> selectBySellerId(@Param("userId") Long userId);
}

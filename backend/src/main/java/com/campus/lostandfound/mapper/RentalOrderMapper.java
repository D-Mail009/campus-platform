package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.RentalOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 租赁订单 Mapper
 */
@Mapper
public interface RentalOrderMapper extends BaseMapper<RentalOrder> {

    @Select("SELECT * FROM rental_order WHERE renter_id = #{userId} ORDER BY created_at DESC")
    List<RentalOrder> selectByRenterId(@Param("userId") Long userId);

    @Select("SELECT * FROM rental_order WHERE owner_id = #{userId} ORDER BY created_at DESC")
    List<RentalOrder> selectByOwnerId(@Param("userId") Long userId);
}

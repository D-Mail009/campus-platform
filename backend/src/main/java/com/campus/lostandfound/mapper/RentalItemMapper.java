package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.RentalItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 租赁物品 Mapper
 */
@Mapper
public interface RentalItemMapper extends BaseMapper<RentalItem> {

    @Select("SELECT * FROM rental_item WHERE status = 'AVAILABLE' ORDER BY created_at DESC")
    List<RentalItem> selectAvailable();

    @Select("SELECT * FROM rental_item WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<RentalItem> selectByUserId(@Param("userId") Long userId);
}

package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.PointGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 积分商品 Mapper 接口
 */
@Mapper
public interface PointGoodsMapper extends BaseMapper<PointGoods> {

    @Select("SELECT * FROM point_goods WHERE status = 'AVAILABLE' AND stock > 0 ORDER BY created_at DESC")
    List<PointGoods> selectAvailable();
}

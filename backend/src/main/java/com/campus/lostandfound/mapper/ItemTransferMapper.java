package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.ItemTransfer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物品转交记录 Mapper 接口
 */
@Mapper
public interface ItemTransferMapper extends BaseMapper<ItemTransfer> {

    /**
     * 根据物品ID查询转交记录
     */
    @Select("SELECT * FROM item_transfer WHERE item_post_id = #{itemPostId} ORDER BY created_at DESC")
    List<ItemTransfer> selectByItemId(@Param("itemPostId") Long itemPostId);
}

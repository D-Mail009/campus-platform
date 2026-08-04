package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.CreditAppeal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 信用积分申诉 Mapper 接口
 */
@Mapper
public interface CreditAppealMapper extends BaseMapper<CreditAppeal> {

    /**
     * 根据用户ID查询申诉记录
     */
    @Select("SELECT * FROM credit_appeal WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<CreditAppeal> selectByUserId(@Param("userId") Long userId);
}

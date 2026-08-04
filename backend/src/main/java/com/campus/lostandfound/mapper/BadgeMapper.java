package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.Badge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 徽章 Mapper 接口
 */
@Mapper
public interface BadgeMapper extends BaseMapper<Badge> {

    @Select("SELECT * FROM badge ORDER BY created_at ASC")
    List<Badge> selectAll();
}

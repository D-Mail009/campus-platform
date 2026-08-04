package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.ClaimRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 物品认领申请 Mapper 接口
 */
@Mapper
public interface ClaimRequestMapper extends BaseMapper<ClaimRequest> {

    /**
     * 根据申请人ID查询认领申请
     */
    @Select("SELECT * FROM claim_request WHERE requester_id = #{requesterId} ORDER BY created_at DESC")
    List<ClaimRequest> selectByRequesterId(@Param("requesterId") Long requesterId);

    /**
     * 根据物品ID查询认领申请
     */
    @Select("SELECT * FROM claim_request WHERE post_id = #{postId} ORDER BY created_at DESC")
    List<ClaimRequest> selectByPostId(@Param("postId") Long postId);
}

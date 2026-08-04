package com.campus.lostandfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.lostandfound.entity.ContactRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 联系请求 Mapper 接口
 */
@Mapper
public interface ContactRequestMapper extends BaseMapper<ContactRequest> {

    /**
     * 根据发起者ID查询发出的联系请求
     */
    @Select("SELECT * FROM contact_request WHERE requester_id = #{requesterId} ORDER BY created_at DESC")
    List<ContactRequest> selectByRequesterId(@Param("requesterId") Long requesterId);

    /**
     * 根据帖子发布者ID查询收到的联系请求
     */
    @Select("SELECT * FROM contact_request WHERE owner_id = #{ownerId} ORDER BY created_at DESC")
    List<ContactRequest> selectByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * 根据帖子ID查询联系请求
     */
    @Select("SELECT * FROM contact_request WHERE post_id = #{postId} ORDER BY created_at DESC")
    List<ContactRequest> selectByPostId(@Param("postId") Long postId);

    /**
     * 检查用户是否已对某帖子发起过联系请求（防重复）
     */
    @Select("SELECT COUNT(*) FROM contact_request WHERE post_id = #{postId} AND requester_id = #{requesterId}")
    int countByPostIdAndRequesterId(@Param("postId") Long postId, @Param("requesterId") Long requesterId);
}
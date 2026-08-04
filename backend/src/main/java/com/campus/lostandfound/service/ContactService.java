package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.ContactRequestDto;

import java.util.Map;

/**
 * 联系请求服务接口
 */
public interface ContactService {

    /**
     * 创建联系请求（失物者联系拾物者）
     */
    Map<String, Object> createContact(ContactRequestDto request);

    /**
     * 获取我发出的联系请求（带帖子详情）
     */
    Map<String, Object> getMySentContacts();

    /**
     * 获取我收到的联系请求（带帖子详情）
     */
    Map<String, Object> getMyReceivedContacts();

    /**
     * 处理联系请求（同意/拒绝）
     */
    void reviewContact(Long contactId, String status, String rejectReason);

    /**
     * 删除联系请求
     */
    void deleteContact(Long contactId);
}
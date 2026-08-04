package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.ItemTransfer;

import java.util.List;

/**
 * 物品转交服务接口
 */
public interface TransferService {

    /**
     * 创建转交记录
     */
    ItemTransfer transferItem(Long itemId, Long fromUserId, Long toUserId, String type, String location, String remark);

    /**
     * 获取物品转交历史
     */
    List<ItemTransfer> getTransferHistory(Long itemId);
}

package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.ItemTransfer;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.ItemTransferMapper;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.TransferService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品转交服务实现类
 */
@Service
public class TransferServiceImpl implements TransferService {

    private static final Logger logger = LoggerFactory.getLogger(TransferServiceImpl.class);

    @Autowired
    private ItemTransferMapper transferMapper;

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    public ItemTransfer transferItem(Long itemId, Long fromUserId, Long toUserId,
                                   String type, String location, String remark) {
        logger.info("创建物品转交记录：物品={}, 从={}, 到={}, 类型={}",
                itemId, fromUserId, toUserId, type);

        ItemPost post = itemPostMapper.selectById(itemId);
        if (post == null) {
            throw new NotFoundException("物品不存在");
        }

        if (!"PUBLISHED".equals(post.getStatus()) && !"RESOLVED".equals(post.getStatus())) {
            throw new BadRequestException("当前物品状态不允许转交");
        }

        ItemTransfer transfer = new ItemTransfer();
        transfer.setItemPostId(itemId);
        transfer.setFromUserId(fromUserId);
        transfer.setToUserId(toUserId);
        transfer.setTransferType(type);
        transfer.setLocation(location);
        transfer.setRemark(remark);
        transfer.setCreatedAt(LocalDateTime.now());

        transferMapper.insert(transfer);

        logger.info("转交记录创建成功，ID={}", transfer.getId());
        return transfer;
    }

    @Override
    public List<ItemTransfer> getTransferHistory(Long itemId) {
        return transferMapper.selectByItemId(itemId);
    }
}

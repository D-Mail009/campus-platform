package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.dto.ContactRequestDto;
import com.campus.lostandfound.entity.ContactRequest;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.ForbiddenException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.ContactRequestMapper;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.ContactService;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.util.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ContactServiceImpl implements ContactService {

    private final ContactRequestMapper contactMapper;
    private final ItemPostMapper itemPostMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public ContactServiceImpl(ContactRequestMapper contactMapper,
                              ItemPostMapper itemPostMapper,
                              UserMapper userMapper,
                              NotificationService notificationService) {
        this.contactMapper = contactMapper;
        this.itemPostMapper = itemPostMapper;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public Map<String, Object> createContact(ContactRequestDto request) {
        Long userId = SecurityUtils.getCurrentUserId();

        ItemPost post = itemPostMapper.selectById(request.getPostId());
        if (post == null) {
            throw new NotFoundException("物品不存在");
        }

        if (!"FOUND".equals(post.getType())) {
            throw new BadRequestException("只能联系拾物帖子的发布者");
        }

        if (userId.equals(post.getUserId())) {
            throw new BadRequestException("不能联系自己的帖子");
        }

        if (contactMapper.countByPostIdAndRequesterId(request.getPostId(), userId) > 0) {
            throw new BadRequestException("您已对该帖子发起过联系请求");
        }

        ContactRequest contact = new ContactRequest();
        contact.setPostId(request.getPostId());
        contact.setRequesterId(userId);
        contact.setOwnerId(post.getUserId());
        contact.setMessage(request.getMessage());
        contact.setContactInfo(request.getContactInfo());
        contact.setItemDescription(request.getItemDescription());
        contact.setStatus("PENDING");
        contact.setCreatedAt(LocalDateTime.now());

        contactMapper.insert(contact);

        notificationService.sendNotification(
                post.getUserId(),
                "CONTACT_REQUEST",
                "有失主想联系您",
                "有人想联系您关于【" + post.getItemName() + "】物品，请及时查看并处理。"
        );

        Map<String, Object> result = new HashMap<>();
        result.put("contact", contact);
        result.put("post", post);
        return result;
    }

    @Override
    public Map<String, Object> getMySentContacts() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ContactRequest> contacts = contactMapper.selectByRequesterId(userId);

        List<Map<String, Object>> result = contacts.stream().map(contact -> {
            Map<String, Object> map = new HashMap<>();
            map.put("contact", contact);

            ItemPost post = itemPostMapper.selectById(contact.getPostId());
            map.put("post", post);

            if (post != null) {
                User owner = userMapper.selectById(post.getUserId());
                map.put("ownerName", owner != null ? owner.getName() : "未知用户");
                // 如果联系请求已同意，返回拾物者的联系方式
                if ("ACCEPTED".equals(contact.getStatus()) && owner != null) {
                    map.put("ownerContact", owner.getContact());
                }
            }

            return map;
        }).toList();

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("contacts", result);
        return resultMap;
    }

    @Override
    public Map<String, Object> getMyReceivedContacts() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ContactRequest> contacts = contactMapper.selectByOwnerId(userId);

        List<Map<String, Object>> result = contacts.stream().map(contact -> {
            Map<String, Object> map = new HashMap<>();
            map.put("contact", contact);

            ItemPost post = itemPostMapper.selectById(contact.getPostId());
            map.put("post", post);

            User requester = userMapper.selectById(contact.getRequesterId());
            map.put("requesterName", requester != null ? requester.getName() : "未知用户");
            map.put("requesterContact", requester != null ? requester.getContact() : null);

            return map;
        }).toList();

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("contacts", result);
        return resultMap;
    }

    @Override
    @Transactional
    public void reviewContact(Long contactId, String status, String rejectReason) {
        Long userId = SecurityUtils.getCurrentUserId();

        ContactRequest contact = contactMapper.selectById(contactId);
        if (contact == null) {
            throw new NotFoundException("联系请求不存在");
        }

        if (!contact.getOwnerId().equals(userId)) {
            throw new ForbiddenException("只有帖子发布者才能处理此请求");
        }

        if (!"PENDING".equals(contact.getStatus())) {
            throw new BadRequestException("该请求已被处理");
        }

        contact.setStatus(status);
        contact.setReviewedAt(LocalDateTime.now());

        if ("REJECTED".equals(status)) {
            contact.setRejectReason(rejectReason);
        }

        contactMapper.updateById(contact);

        ItemPost post = itemPostMapper.selectById(contact.getPostId());
        String itemName = post != null ? post.getItemName() : "物品";

        if ("ACCEPTED".equals(status)) {
            notificationService.sendNotification(
                    contact.getRequesterId(),
                    "CONTACT_ACCEPTED",
                    "联系请求已通过",
                    "恭喜！拾物者已同意您的联系请求，您可以查看联系方式联系对方领取【" + itemName + "】。"
            );
        } else if ("REJECTED".equals(status)) {
            notificationService.sendNotification(
                    contact.getRequesterId(),
                    "CONTACT_REJECTED",
                    "联系请求被拒绝",
                    "很抱歉，拾物者拒绝了您的联系请求，原因：" + (rejectReason != null ? rejectReason : "未说明")
            );
        }
    }

    @Override
    public void deleteContact(Long contactId) {
        Long userId = SecurityUtils.getCurrentUserId();

        ContactRequest contact = contactMapper.selectById(contactId);
        if (contact == null) {
            throw new NotFoundException("联系请求不存在");
        }

        if (!contact.getRequesterId().equals(userId) && !contact.getOwnerId().equals(userId)) {
            throw new ForbiddenException("无权删除此联系请求");
        }

        contactMapper.deleteById(contactId);
    }
}

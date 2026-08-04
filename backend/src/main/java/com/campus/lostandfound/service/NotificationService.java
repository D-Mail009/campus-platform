package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.Notification;

import java.util.List;

/**
 * 通知服务接口。
 */
public interface NotificationService {

    /**
     * 获取用户的通知列表，按创建时间倒序排列。
     */
    List<Notification> getNotifications(Long userId);

    /**
     * 将指定通知标记为已读。
     */
    void markAsRead(Long userId, Long notificationId);

    /**
     * 获取用户未读通知数量。
     */
    int getUnreadCount(Long userId);

    /**
     * 发送通知（内部方法，供其他 Service 调用）。
     */
    void sendNotification(Long userId, String type, String title, String content);
}

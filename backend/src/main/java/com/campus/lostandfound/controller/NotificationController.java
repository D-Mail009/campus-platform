package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.Notification;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.util.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Result<List<Notification>> getNotifications() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Notification> notifications = notificationService.getNotifications(userId);
        return Result.success(notifications);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        notificationService.markAsRead(userId, id);
        return Result.success("标记已读成功", null);
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId();
        int count = notificationService.getUnreadCount(userId);
        return Result.success(count);
    }
}

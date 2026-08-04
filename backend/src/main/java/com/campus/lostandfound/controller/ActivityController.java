package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.ActivityRequest;
import com.campus.lostandfound.dto.RegistrationRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.Activity;
import com.campus.lostandfound.entity.ActivityRegistration;
import com.campus.lostandfound.service.ActivityService;
import com.campus.lostandfound.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private static final Logger logger = LoggerFactory.getLogger(ActivityController.class);

    @Autowired
    private ActivityService activityService;

    @PostMapping
    public Result<Long> createActivity(@RequestBody ActivityRequest request) {
        Long organizerId = SecurityUtils.getCurrentUserId();
        Long activityId = activityService.createActivity(organizerId, request);
        return Result.success(activityId);
    }

    @PostMapping("/{id}/images")
    public Result<List<String>> uploadImages(@PathVariable Long id, @RequestParam("images") MultipartFile[] images) {
        Long userId = SecurityUtils.getCurrentUserId();
        try {
            List<byte[]> imageBytes = new java.util.ArrayList<>();
            for (MultipartFile file : images) {
                imageBytes.add(file.getBytes());
            }
            List<String> imageUrls = activityService.uploadImages(id, imageBytes);
            return Result.success(imageUrls);
        } catch (Exception e) {
            return Result.error(500, "图片上传失败：" + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateActivity(@PathVariable Long id, @RequestBody ActivityRequest request) {
        Long organizerId = SecurityUtils.getCurrentUserId();
        activityService.updateActivity(organizerId, id, request);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        Long organizerId = SecurityUtils.getCurrentUserId();
        activityService.deleteActivity(organizerId, id);
        return Result.success(null);
    }

    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return Result.success(activity);
    }

    @GetMapping
    public Result<Page<Activity>> getActivityList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<Activity> result = activityService.getActivityList(page, size, category, status, keyword);
        return Result.success(result);
    }

    @GetMapping("/search")
    public Result<Page<Activity>> searchActivities(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Activity> result = activityService.searchActivities(keyword, page, size);
        return Result.success(result);
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publishActivity(@PathVariable Long id) {
        Long organizerId = SecurityUtils.getCurrentUserId();
        activityService.publishActivity(organizerId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancelActivity(@PathVariable Long id) {
        Long organizerId = SecurityUtils.getCurrentUserId();
        activityService.cancelActivity(organizerId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/register")
    public Result<Void> registerActivity(@PathVariable Long id, @RequestBody(required = false) RegistrationRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        activityService.registerActivity(userId, id, request);
        return Result.success(null);
    }

    @DeleteMapping("/{id}/register")
    public Result<Void> cancelRegistration(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        activityService.cancelRegistration(userId, id);
        return Result.success(null);
    }

    @GetMapping("/{id}/registrations")
    public Result<List<ActivityRegistration>> getActivityRegistrations(@PathVariable Long id) {
        List<ActivityRegistration> registrations = activityService.getActivityRegistrations(id);
        return Result.success(registrations);
    }

    @PutMapping("/registration/{registrationId}/approve")
    public Result<Void> approveRegistration(@PathVariable Long registrationId, @RequestParam Long activityId) {
        activityService.approveRegistration(activityId, registrationId);
        return Result.success(null);
    }

    @PutMapping("/registration/{registrationId}/reject")
    public Result<Void> rejectRegistration(@PathVariable Long registrationId, @RequestParam Long activityId, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        activityService.rejectRegistration(activityId, registrationId, reason);
        return Result.success(null);
    }

    @PostMapping("/{id}/checkin")
    public Result<Void> checkIn(@PathVariable Long id, @RequestParam String checkInCode) {
        Long userId = SecurityUtils.getCurrentUserId();
        activityService.checkIn(id, userId, checkInCode);
        return Result.success(null);
    }

    @PostMapping("/{id}/manual-checkin")
    public Result<Void> manualCheckIn(@PathVariable Long id, @RequestParam Long userId) {
        activityService.manualCheckIn(id, userId);
        return Result.success(null);
    }

    @GetMapping("/registration/my")
    public Result<Page<ActivityRegistration>> getMyRegistrations(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<ActivityRegistration> result = activityService.getMyRegistrations(userId, page, size);
        return Result.success(result);
    }
}

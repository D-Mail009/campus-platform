package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.ActivityParticipantVO;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.Activity;
import com.campus.lostandfound.service.ActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/activity")
public class AdminActivityController {

    private static final Logger logger = LoggerFactory.getLogger(AdminActivityController.class);

    @Autowired
    private ActivityService activityService;

    @GetMapping("/list")
    public Result<Page<Activity>> getActivityList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<Activity> result = activityService.getAdminActivityList(page, size, status, keyword);
        return Result.success(result);
    }

    @GetMapping("/pending")
    public Result<Page<Activity>> getPendingActivities(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Activity> result = activityService.getPendingActivities(page, size);
        return Result.success(result);
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approveActivity(@PathVariable Long id) {
        activityService.approveActivity(id);
        return Result.success(null);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> rejectActivity(@PathVariable Long id, @RequestParam String reason) {
        activityService.rejectActivity(id, reason);
        return Result.success(null);
    }

    @PutMapping("/approve-batch")
    public Result<Void> approveBatchActivities(@RequestBody Long[] ids) {
        activityService.approveBatchActivities(ids);
        return Result.success(null);
    }

    @PutMapping("/reject-batch")
    public Result<Void> rejectBatchActivities(@RequestBody BatchRejectRequest request) {
        activityService.rejectBatchActivities(request.getIds(), request.getReason());
        return Result.success(null);
    }

    @GetMapping("/{id}/participants")
    public Result<List<ActivityParticipantVO>> getParticipants(@PathVariable Long id) {
        List<ActivityParticipantVO> participants = activityService.getParticipantsByActivityId(id);
        return Result.success(participants);
    }

    @PostMapping("/{id}/participants")
    public Result<Boolean> addParticipant(@PathVariable Long id, @RequestParam Long userId) {
        boolean result = activityService.addParticipant(id, userId);
        return Result.success(result);
    }

    @DeleteMapping("/{id}/participants/{userId}")
    public Result<Boolean> removeParticipant(@PathVariable Long id, @PathVariable Long userId) {
        boolean result = activityService.removeParticipant(id, userId);
        return Result.success(result);
    }

    @PutMapping("/{id}/registration/{registrationId}/approve")
    public Result<Void> approveRegistration(@PathVariable Long id, @PathVariable Long registrationId) {
        activityService.approveRegistration(id, registrationId);
        return Result.success(null);
    }

    @PutMapping("/{id}/registration/{registrationId}/reject")
    public Result<Void> rejectRegistration(@PathVariable Long id, @PathVariable Long registrationId, @RequestBody(required = false) java.util.Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        activityService.rejectRegistration(id, registrationId, reason);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.adminDeleteActivity(id);
        return Result.success(null);
    }

    public static class BatchRejectRequest {
        private Long[] ids;
        private String reason;

        public Long[] getIds() {
            return ids;
        }

        public void setIds(Long[] ids) {
            this.ids = ids;
        }

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}

package com.campus.lostandfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.ActivityParticipantVO;
import com.campus.lostandfound.dto.ActivityRequest;
import com.campus.lostandfound.dto.ActivityStatsResponse;
import com.campus.lostandfound.dto.RegistrationRequest;
import com.campus.lostandfound.entity.Activity;
import com.campus.lostandfound.entity.ActivityRegistration;

import java.util.List;

public interface ActivityService {

    Long createActivity(Long organizerId, ActivityRequest request);

    void updateActivity(Long organizerId, Long activityId, ActivityRequest request);

    void deleteActivity(Long organizerId, Long activityId);

    Activity getActivityById(Long activityId);

    Page<Activity> getActivityList(Integer page, Integer size, String category, String status, String keyword);

    Page<Activity> searchActivities(String keyword, Integer page, Integer size);

    void publishActivity(Long organizerId, Long activityId);

    void cancelActivity(Long organizerId, Long activityId);

    void registerActivity(Long userId, Long activityId, RegistrationRequest request);

    void cancelRegistration(Long userId, Long activityId);

    List<ActivityRegistration> getActivityRegistrations(Long activityId);

    void approveRegistration(Long activityId, Long registrationId);

    void rejectRegistration(Long activityId, Long registrationId, String reason);

    void checkIn(Long activityId, Long userId, String checkInCode);

    void manualCheckIn(Long activityId, Long userId);

    Page<ActivityRegistration> getMyRegistrations(Long userId, Integer page, Integer size);

    ActivityStatsResponse getActivityStats();

    ActivityStatsResponse getParticipationStats(Long activityId);

    ActivityStatsResponse getCheckInStats(Long activityId);

    Page<Activity> getPendingActivities(Integer page, Integer size);

    Page<Activity> getAdminActivityList(Integer page, Integer size, String status, String keyword);

    void approveActivity(Long activityId);

    void rejectActivity(Long activityId, String reason);

    void approveBatchActivities(Long[] ids);

    void rejectBatchActivities(Long[] ids, String reason);

    List<String> uploadImages(Long activityId, List<byte[]> images) throws Exception;

    List<ActivityParticipantVO> getParticipantsByActivityId(Long activityId);

    boolean addParticipant(Long activityId, Long userId);

    boolean removeParticipant(Long activityId, Long userId);

    void adminDeleteActivity(Long activityId);
}

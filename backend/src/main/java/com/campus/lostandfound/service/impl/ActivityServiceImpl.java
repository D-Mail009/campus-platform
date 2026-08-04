package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.ActivityParticipantVO;
import com.campus.lostandfound.dto.ActivityRequest;
import com.campus.lostandfound.dto.ActivityStatsResponse;
import com.campus.lostandfound.dto.RegistrationRequest;
import com.campus.lostandfound.entity.Activity;
import com.campus.lostandfound.entity.ActivityImage;
import com.campus.lostandfound.entity.ActivityNotification;
import com.campus.lostandfound.entity.ActivityRegistration;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.BusinessException;
import com.campus.lostandfound.mapper.*;
import com.campus.lostandfound.service.ActivityService;
import com.campus.lostandfound.service.FileStorageService;
import com.campus.lostandfound.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityServiceImpl.class);

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityImageMapper imageMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private ActivityNotificationMapper notificationMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Long createActivity(Long organizerId, ActivityRequest request) {
        logger.info("创建活动，组织者ID：{}，标题：{}", organizerId, request.getTitle());

        Activity activity = new Activity();
        activity.setOrganizerId(organizerId);
        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCategory(request.getCategory());
        activity.setTags(request.getTags());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setLocation(request.getLocation());
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setCurrentParticipants(0);
        activity.setRegistrationDeadline(request.getRegistrationDeadline());
        activity.setContactPhone(request.getContactPhone());
        activity.setContactEmail(request.getContactEmail());
        activity.setCheckInCode(request.getCheckInCode());
        activity.setStatus("PENDING");
        activity.setViewCount(0);
        activity.setCreatedAt(LocalDateTime.now());

        activityMapper.insert(activity);

        logger.info("活动创建成功，ID：{}", activity.getId());
        return activity.getId();
    }

    @Override
    @Transactional
    public void updateActivity(Long organizerId, Long activityId, ActivityRequest request) {
        logger.info("更新活动，组织者ID：{}，活动ID：{}", organizerId, activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!activity.getOrganizerId().equals(organizerId)) {
            throw new BusinessException("无权限修改此活动");
        }
        if ("PUBLISHED".equals(activity.getStatus()) || "ONGOING".equals(activity.getStatus())
                || "ENDED".equals(activity.getStatus())) {
            throw new BusinessException("该状态不允许修改");
        }

        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCategory(request.getCategory());
        activity.setTags(request.getTags());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setLocation(request.getLocation());
        activity.setMaxParticipants(request.getMaxParticipants());
        activity.setRegistrationDeadline(request.getRegistrationDeadline());
        activity.setContactPhone(request.getContactPhone());
        activity.setContactEmail(request.getContactEmail());
        activity.setCheckInCode(request.getCheckInCode());
        activity.setUpdatedAt(LocalDateTime.now());

        activityMapper.updateById(activity);
        logger.info("活动更新成功，ID：{}", activityId);
    }

    @Override
    @Transactional
    public void deleteActivity(Long organizerId, Long activityId) {
        logger.info("删除活动，组织者ID：{}，活动ID：{}", organizerId, activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!activity.getOrganizerId().equals(organizerId)) {
            throw new BusinessException("无权限删除此活动");
        }

        QueryWrapper<ActivityRegistration> regQuery = new QueryWrapper<>();
        regQuery.eq("activity_id", activityId);
        registrationMapper.delete(regQuery);

        QueryWrapper<ActivityNotification> notifQuery = new QueryWrapper<>();
        notifQuery.eq("activity_id", activityId);
        notificationMapper.delete(notifQuery);

        activityMapper.deleteById(activityId);
        logger.info("活动删除成功，ID：{}", activityId);
    }

    @Override
    public Activity getActivityById(Long activityId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity != null) {
            activity.setViewCount(activity.getViewCount() + 1);
            activityMapper.updateById(activity);

            // 加载图片
            QueryWrapper<ActivityImage> imageQuery = new QueryWrapper<>();
            imageQuery.eq("activity_id", activityId);
            imageQuery.orderByAsc("sort_order");
            List<ActivityImage> images = imageMapper.selectList(imageQuery);
            if (images != null && !images.isEmpty()) {
                String imageUrls = images.stream()
                        .map(ActivityImage::getImageUrl)
                        .collect(Collectors.joining(","));
                activity.setImages(imageUrls);
            }
        }
        return activity;
    }

    @Override
    public Page<Activity> getActivityList(Integer page, Integer size, String category, String status, String keyword) {
        Page<Activity> pageParam = new Page<>(page, size);
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        } else {
            queryWrapper.in("status", "PUBLISHED", "ONGOING");
        }

        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(w -> w.like("title", keyword).or().like("description", keyword));
        }

        queryWrapper.orderByDesc("start_time");
        Page<Activity> resultPage = activityMapper.selectPage(pageParam, queryWrapper);

        // 批量加载图片
        if (resultPage.getRecords() != null && !resultPage.getRecords().isEmpty()) {
            List<Long> activityIds = resultPage.getRecords().stream()
                    .map(Activity::getId)
                    .collect(Collectors.toList());

            QueryWrapper<ActivityImage> imageQuery = new QueryWrapper<>();
            imageQuery.in("activity_id", activityIds);
            imageQuery.orderByAsc("sort_order");
            List<ActivityImage> allImages = imageMapper.selectList(imageQuery);

            // 按activityId分组
            Map<Long, List<ActivityImage>> imageMap = allImages.stream()
                    .collect(Collectors.groupingBy(ActivityImage::getActivityId));

            // 设置到每个activity
            for (Activity activity : resultPage.getRecords()) {
                List<ActivityImage> images = imageMap.get(activity.getId());
                if (images != null && !images.isEmpty()) {
                    String imageUrls = images.stream()
                            .map(ActivityImage::getImageUrl)
                            .collect(Collectors.joining(","));
                    activity.setImages(imageUrls);
                }
            }
        }

        return resultPage;
    }

    @Override
    public Page<Activity> searchActivities(String keyword, Integer page, Integer size) {
        return getActivityList(page, size, null, null, keyword);
    }

    @Override
    @Transactional
    public void publishActivity(Long organizerId, Long activityId) {
        logger.info("发布活动，组织者ID：{}，活动ID：{}", organizerId, activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!activity.getOrganizerId().equals(organizerId)) {
            throw new BusinessException("无权限操作此活动");
        }
        if (!"DRAFT".equals(activity.getStatus()) && !"CANCELLED".equals(activity.getStatus())) {
            throw new BusinessException("该状态不允许发布");
        }

        activity.setStatus("PUBLISHED");
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);

        logger.info("活动发布成功，ID：{}", activityId);
    }

    @Override
    @Transactional
    public void cancelActivity(Long organizerId, Long activityId) {
        logger.info("取消活动，组织者ID：{}，活动ID：{}", organizerId, activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!activity.getOrganizerId().equals(organizerId)) {
            throw new BusinessException("无权限操作此活动");
        }

        activity.setStatus("CANCELLED");
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);

        sendNotification(activityId, "活动取消通知", "活动【" + activity.getTitle() + "】已取消", "CANCEL");

        logger.info("活动取消成功，ID：{}", activityId);
    }

    @Override
    @Transactional
    public void registerActivity(Long userId, Long activityId, RegistrationRequest request) {
        logger.info("报名活动，用户ID：{}，活动ID：{}", userId, activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"PUBLISHED".equals(activity.getStatus())) {
            throw new BusinessException("活动未发布");
        }
        if (activity.getEndTime() != null && LocalDateTime.now().isAfter(activity.getEndTime())) {
            throw new BusinessException("活动已结束，无法报名");
        }
        if (activity.getRegistrationDeadline() != null
                && LocalDateTime.now().isAfter(activity.getRegistrationDeadline())) {
            throw new BusinessException("报名已截止");
        }

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);
        Long count = registrationMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("您已报名过此活动");
        }

        if (activity.getMaxParticipants() != null
                && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new BusinessException("报名人数已满");
        }

        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setStatus("PENDING");
        registration.setRemarks(request != null ? request.getRemarks() : null);
        registration.setRegistrationTime(LocalDateTime.now());
        registration.setUpdatedAt(LocalDateTime.now());

        registrationMapper.insert(registration);

        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);

        sendNotification(activityId, "报名成功", "您已成功报名活动【" + activity.getTitle() + "】", "REGISTRATION");

        logger.info("活动报名成功");
    }

    @Override
    @Transactional
    public void cancelRegistration(Long userId, Long activityId) {
        logger.info("取消报名，用户ID：{}，活动ID：{}", userId, activityId);

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);
        ActivityRegistration registration = registrationMapper.selectOne(queryWrapper);

        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }

        Activity activity = activityMapper.selectById(activityId);
        if ("ATTENDED".equals(registration.getStatus())) {
            throw new BusinessException("已签到，无法取消");
        }

        registrationMapper.deleteById(registration.getId());

        if (activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activity.setUpdatedAt(LocalDateTime.now());
            activityMapper.updateById(activity);
        }

        sendNotification(activityId, "取消报名通知", "您已取消活动【" + activity.getTitle() + "】的报名", "CANCEL");

        logger.info("取消报名成功");
    }

    @Override
    public List<ActivityRegistration> getActivityRegistrations(Long activityId) {
        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId);
        queryWrapper.orderByDesc("registration_time");
        return registrationMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public void approveRegistration(Long activityId, Long registrationId) {
        logger.info("审核通过报名，活动ID：{}，报名ID：{}", activityId, registrationId);

        ActivityRegistration registration = registrationMapper.selectById(registrationId);
        if (registration == null || !registration.getActivityId().equals(activityId)) {
            throw new BusinessException("报名记录不存在");
        }

        registration.setStatus("APPROVED");
        registration.setReviewedAt(LocalDateTime.now());
        registration.setUpdatedAt(LocalDateTime.now());
        registrationMapper.updateById(registration);

        logger.info("报名审核通过");
    }

    @Override
    @Transactional
    public void rejectRegistration(Long activityId, Long registrationId, String reason) {
        logger.info("审核拒绝报名，活动ID：{}，报名ID：{}", activityId, registrationId);

        ActivityRegistration registration = registrationMapper.selectById(registrationId);
        if (registration == null || !registration.getActivityId().equals(activityId)) {
            throw new BusinessException("报名记录不存在");
        }

        registration.setStatus("REJECTED");
        registration.setRejectReason(reason);
        registration.setReviewedAt(LocalDateTime.now());
        registration.setUpdatedAt(LocalDateTime.now());
        registrationMapper.updateById(registration);

        Activity activity = activityMapper.selectById(activityId);
        if (activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activity.setUpdatedAt(LocalDateTime.now());
            activityMapper.updateById(activity);
        }

        logger.info("报名审核拒绝");
    }

    @Override
    @Transactional
    public void checkIn(Long activityId, Long userId, String checkInCode) {
        logger.info("签到，活动ID：{}，用户ID：{}，签到码：{}", activityId, userId, checkInCode);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        // 验证签到码
        if (activity.getCheckInCode() == null || !activity.getCheckInCode().equals(checkInCode)) {
            throw new BusinessException("签到码错误");
        }

        // 检查时间是否在活动期间
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime())) {
            throw new BusinessException("活动尚未开始，无法签到");
        }
        if (now.isAfter(activity.getEndTime())) {
            throw new BusinessException("活动已结束，无法签到");
        }

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);
        ActivityRegistration registration = registrationMapper.selectOne(queryWrapper);

        if (registration == null) {
            throw new BusinessException("未报名该活动");
        }

        if (!"APPROVED".equals(registration.getStatus())) {
            throw new BusinessException("报名未审核通过，无法签到");
        }

        if (registration.getCheckInTime() != null) {
            throw new BusinessException("已完成签到");
        }

        registration.setCheckInTime(LocalDateTime.now());
        registration.setStatus("ATTENDED");
        registration.setUpdatedAt(LocalDateTime.now());
        registrationMapper.updateById(registration);

        logger.info("签到成功");
    }

    @Override
    @Transactional
    public void manualCheckIn(Long activityId, Long userId) {
        logger.info("手动签到，活动ID：{}，用户ID：{}", activityId, userId);

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);
        ActivityRegistration registration = registrationMapper.selectOne(queryWrapper);

        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }

        if (registration.getCheckInTime() != null) {
            throw new BusinessException("已完成签到");
        }

        registration.setCheckInTime(LocalDateTime.now());
        registration.setStatus("ATTENDED");
        registration.setUpdatedAt(LocalDateTime.now());
        registrationMapper.updateById(registration);

        logger.info("手动签到成功");
    }

    @Override
    public Page<ActivityRegistration> getMyRegistrations(Long userId, Integer page, Integer size) {
        Page<ActivityRegistration> pageParam = new Page<>(page, size);
        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("registration_time");
        return registrationMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public ActivityStatsResponse getActivityStats() {
        ActivityStatsResponse stats = new ActivityStatsResponse();

        QueryWrapper<Activity> actQuery = new QueryWrapper<>();
        actQuery.eq("status", "PUBLISHED");
        Long publishedCount = activityMapper.selectCount(actQuery);

        QueryWrapper<Activity> totalQuery = new QueryWrapper<>();
        Long totalCount = activityMapper.selectCount(totalQuery);

        QueryWrapper<ActivityRegistration> regQuery = new QueryWrapper<>();
        Long totalParticipants = registrationMapper.selectCount(regQuery);

        QueryWrapper<ActivityRegistration> checkInQuery = new QueryWrapper<>();
        checkInQuery.eq("status", "ATTENDED");
        Long totalCheckIns = registrationMapper.selectCount(checkInQuery);

        stats.setTotalActivities(totalCount);
        stats.setPublishedActivities(publishedCount);
        stats.setTotalParticipants(totalParticipants);
        stats.setTotalCheckIns(totalCheckIns);
        stats.setCheckInRate(totalParticipants > 0 ? (double) totalCheckIns / totalParticipants * 100 : 0.0);

        QueryWrapper<Activity> catQuery = new QueryWrapper<>();
        catQuery.select("category").groupBy("category");
        List<Activity> activities = activityMapper.selectList(catQuery);
        Map<String, Long> categoryDist = new HashMap<>();
        for (Activity activity : activities) {
            categoryDist.put(activity.getCategory(),
                    activityMapper.selectCount(new QueryWrapper<Activity>().eq("category", activity.getCategory())));
        }
        stats.setCategoryDistribution(categoryDist);

        return stats;
    }

    @Override
    public ActivityStatsResponse getParticipationStats(Long activityId) {
        ActivityStatsResponse stats = new ActivityStatsResponse();

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId);
        Long totalParticipants = registrationMapper.selectCount(queryWrapper);

        queryWrapper.eq("status", "APPROVED");
        Long approvedCount = registrationMapper.selectCount(queryWrapper);

        stats.setTotalParticipants(totalParticipants);
        stats.setPublishedActivities(approvedCount);

        return stats;
    }

    @Override
    public ActivityStatsResponse getCheckInStats(Long activityId) {
        ActivityStatsResponse stats = new ActivityStatsResponse();

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId);
        Long totalParticipants = registrationMapper.selectCount(queryWrapper);

        queryWrapper.eq("status", "ATTENDED");
        Long checkInCount = registrationMapper.selectCount(queryWrapper);

        stats.setTotalParticipants(totalParticipants);
        stats.setTotalCheckIns(checkInCount);
        stats.setCheckInRate(totalParticipants > 0 ? (double) checkInCount / totalParticipants * 100 : 0.0);

        return stats;
    }

    @Override
    public Page<Activity> getPendingActivities(Integer page, Integer size) {
        Page<Activity> pageParam = new Page<>(page, size);
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", "PENDING");
        queryWrapper.orderByDesc("created_at");
        return activityMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public Page<Activity> getAdminActivityList(Integer page, Integer size, String status, String keyword) {
        Page<Activity> pageParam = new Page<>(page, size);
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();

        if (status != null && !status.isEmpty() && !"ALL".equals(status)) {
            queryWrapper.eq("status", status);
        }

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(w -> w.like("title", keyword).or().like("description", keyword));
        }

        queryWrapper.orderByDesc("created_at");
        Page<Activity> resultPage = activityMapper.selectPage(pageParam, queryWrapper);

        if (resultPage.getRecords() != null && !resultPage.getRecords().isEmpty()) {
            List<Long> activityIds = resultPage.getRecords().stream()
                    .map(Activity::getId)
                    .collect(Collectors.toList());

            QueryWrapper<ActivityImage> imageQuery = new QueryWrapper<>();
            imageQuery.in("activity_id", activityIds);
            imageQuery.orderByAsc("sort_order");
            List<ActivityImage> allImages = imageMapper.selectList(imageQuery);

            Map<Long, List<ActivityImage>> imageMap = allImages.stream()
                    .collect(Collectors.groupingBy(ActivityImage::getActivityId));

            for (Activity activity : resultPage.getRecords()) {
                List<ActivityImage> images = imageMap.get(activity.getId());
                if (images != null && !images.isEmpty()) {
                    String imageUrls = images.stream()
                            .map(ActivityImage::getImageUrl)
                            .collect(Collectors.joining(","));
                    activity.setImages(imageUrls);
                }
            }
        }

        return resultPage;
    }

    @Override
    public List<ActivityParticipantVO> getParticipantsByActivityId(Long activityId) {
        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId);
        queryWrapper.orderByDesc("registration_time");
        List<ActivityRegistration> registrations = registrationMapper.selectList(queryWrapper);

        List<ActivityParticipantVO> result = new ArrayList<>();
        for (ActivityRegistration reg : registrations) {
            ActivityParticipantVO vo = new ActivityParticipantVO();
            vo.setId(reg.getId());
            vo.setActivityId(reg.getActivityId());
            vo.setUserId(reg.getUserId());
            vo.setStatus(reg.getStatus());
            vo.setRegistrationTime(reg.getRegistrationTime());
            vo.setCheckInTime(reg.getCheckInTime());

            User user = userMapper.selectById(reg.getUserId());
            if (user != null) {
                vo.setStudentId(user.getStudentId());
                vo.setUserName(user.getName());
                vo.setUserEmail(user.getEmail());
            }

            result.add(vo);
        }

        return result;
    }

    @Override
    @Transactional
    public boolean addParticipant(Long activityId, Long userId) {
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        if (activity.getMaxParticipants() != null
                && activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new BusinessException("报名人数已满");
        }

        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);
        Long count = registrationMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("该用户已报名此活动");
        }

        ActivityRegistration registration = new ActivityRegistration();
        registration.setActivityId(activityId);
        registration.setUserId(userId);
        registration.setStatus("APPROVED");
        registration.setRegistrationTime(LocalDateTime.now());
        registration.setUpdatedAt(LocalDateTime.now());
        registration.setReviewedAt(LocalDateTime.now());

        registrationMapper.insert(registration);

        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);

        logger.info("添加活动参与人员成功，活动ID：{}，用户ID：{}", activityId, userId);
        return true;
    }

    @Override
    @Transactional
    public boolean removeParticipant(Long activityId, Long userId) {
        QueryWrapper<ActivityRegistration> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);
        ActivityRegistration registration = registrationMapper.selectOne(queryWrapper);

        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }

        if ("ATTENDED".equals(registration.getStatus())) {
            throw new BusinessException("已签到，无法移除");
        }

        registrationMapper.deleteById(registration.getId());

        Activity activity = activityMapper.selectById(activityId);
        if (activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activity.setUpdatedAt(LocalDateTime.now());
            activityMapper.updateById(activity);
        }

        logger.info("移除活动参与人员成功，活动ID：{}，用户ID：{}", activityId, userId);
        return true;
    }

    @Override
    public void approveActivity(Long activityId) {
        logger.info("审核通过活动，活动ID：{}", activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"PENDING".equals(activity.getStatus())) {
            throw new BusinessException("该活动状态不允许审核");
        }

        activity.setStatus("PUBLISHED");
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);

        logger.info("活动审核通过，ID：{}", activityId);
    }

    @Override
    public void rejectActivity(Long activityId, String reason) {
        logger.info("审核拒绝活动，活动ID：{}", activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (!"PENDING".equals(activity.getStatus())) {
            throw new BusinessException("该活动状态不允许审核");
        }

        activity.setStatus("REJECTED");
        activity.setUpdatedAt(LocalDateTime.now());
        activityMapper.updateById(activity);

        logger.info("活动审核拒绝，ID：{}", activityId);
    }

    @Override
    public void approveBatchActivities(Long[] ids) {
        logger.info("批量审核通过活动，数量：{}", ids.length);

        for (Long id : ids) {
            approveActivity(id);
        }

        logger.info("批量审核通过完成");
    }

    @Override
    public void rejectBatchActivities(Long[] ids, String reason) {
        logger.info("批量审核拒绝活动，数量：{}", ids.length);

        for (Long id : ids) {
            rejectActivity(id, reason);
        }

        logger.info("批量审核拒绝完成");
    }

    private String generateCheckInCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void sendNotification(Long activityId, String title, String content, String type) {
        ActivityNotification notification = new ActivityNotification();
        notification.setActivityId(activityId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotificationType(type);
        notification.setSentAt(LocalDateTime.now());
        notification.setCreatedAt(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    @Override
    @Transactional
    public List<String> uploadImages(Long activityId, List<byte[]> images) throws Exception {
        logger.info("上传活动图片，活动ID：{}，数量：{}", activityId, images.size());

        List<String> imageUrls = new ArrayList<>();

        for (int i = 0; i < images.size(); i++) {
            byte[] imageBytes = images.get(i);

            String imageUrl = fileStorageService.uploadFile(imageBytes, "activity", activityId);

            ActivityImage image = new ActivityImage();
            image.setActivityId(activityId);
            image.setImageUrl(imageUrl);
            image.setSortOrder(i);
            image.setCreatedAt(LocalDateTime.now());

            imageMapper.insert(image);
            imageUrls.add(imageUrl);
        }

        logger.info("活动图片上传成功，活动ID：{}", activityId);
        return imageUrls;
    }

    @Override
    @Transactional
    public void adminDeleteActivity(Long activityId) {
        logger.info("管理员删除活动，活动ID：{}", activityId);

        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        QueryWrapper<ActivityRegistration> regQuery = new QueryWrapper<>();
        regQuery.eq("activity_id", activityId);
        registrationMapper.delete(regQuery);

        QueryWrapper<ActivityNotification> notifQuery = new QueryWrapper<>();
        notifQuery.eq("activity_id", activityId);
        notificationMapper.delete(notifQuery);

        QueryWrapper<ActivityImage> imageQuery = new QueryWrapper<>();
        imageQuery.eq("activity_id", activityId);
        imageMapper.delete(imageQuery);

        activityMapper.deleteById(activityId);
        logger.info("管理员删除活动成功，ID：{}", activityId);
    }
}

package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.ActivityStatsResponse;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.ActivityService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activity/stats")
public class ActivityStatsController {

    private static final Logger logger = LoggerFactory.getLogger(ActivityStatsController.class);

    @Autowired
    private ActivityService activityService;

    @GetMapping("/overview")
    public Result<ActivityStatsResponse> getOverview() {
        ActivityStatsResponse stats = activityService.getActivityStats();
        return Result.success(stats);
    }

    @GetMapping("/participation")
    public Result<ActivityStatsResponse> getParticipationStats(@RequestParam Long activityId) {
        ActivityStatsResponse stats = activityService.getParticipationStats(activityId);
        return Result.success(stats);
    }

    @GetMapping("/checkin")
    public Result<ActivityStatsResponse> getCheckInStats(@RequestParam Long activityId) {
        ActivityStatsResponse stats = activityService.getCheckInStats(activityId);
        return Result.success(stats);
    }
}

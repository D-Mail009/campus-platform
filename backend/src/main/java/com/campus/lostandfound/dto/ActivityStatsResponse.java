package com.campus.lostandfound.dto;

import lombok.Data;

import java.util.Map;

@Data
public class ActivityStatsResponse {
    private Long totalActivities;
    private Long publishedActivities;
    private Long totalParticipants;
    private Long totalCheckIns;
    private Double checkInRate;
    private Map<String, Long> categoryDistribution;
}

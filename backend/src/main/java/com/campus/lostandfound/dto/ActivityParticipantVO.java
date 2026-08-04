package com.campus.lostandfound.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ActivityParticipantVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long activityId;

    private Long userId;

    private String studentId;

    private String userName;

    private String userEmail;

    private String status;

    private LocalDateTime registrationTime;

    private LocalDateTime checkInTime;
}
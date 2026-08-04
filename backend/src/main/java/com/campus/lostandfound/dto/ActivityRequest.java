package com.campus.lostandfound.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityRequest {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String tags;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Integer maxParticipants;
    private LocalDateTime registrationDeadline;
    private String contactPhone;
    private String contactEmail;
    private String checkInCode;
}

package com.campus.lostandfound.dto;

import com.campus.lostandfound.entity.User;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String studentId;
    private String name;
    private String department;
    private String contact;
    private String email;
    private Integer creditScore;
    private String role;
    private String status;

    public static UserResponse fromUser(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setStudentId(user.getStudentId());
        response.setName(user.getName());
        response.setDepartment(user.getDepartment());
        response.setContact(user.getContact());
        response.setEmail(user.getEmail());
        response.setCreditScore(user.getCreditScore());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        return response;
    }
}

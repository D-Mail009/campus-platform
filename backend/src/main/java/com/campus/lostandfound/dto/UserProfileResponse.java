package com.campus.lostandfound.dto;

import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.service.CreditService;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户个人资料响应 DTO，包含信用等级信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserProfileResponse extends UserResponse {

    /** 信用等级 */
    private String creditLevel;

    public static UserProfileResponse fromUser(User user) {
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setStudentId(user.getStudentId());
        response.setName(user.getName());
        response.setDepartment(user.getDepartment());
        response.setContact(user.getContact());
        response.setEmail(user.getEmail());
        response.setCreditScore(user.getCreditScore());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreditLevel(calculateCreditLevel(user.getCreditScore()));
        return response;
    }

    /**
     * 根据信用积分计算信用等级。
     */
    public static String calculateCreditLevel(int creditScore) {
        if (creditScore <= 20) {
            return "1级";
        } else if (creditScore <= 50) {
            return "2级";
        } else if (creditScore <= 100) {
            return "3级";
        } else if (creditScore <= 200) {
            return "4级";
        } else {
            return "5级";
        }
    }
}

package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.dto.TokenResponse;
import com.campus.lostandfound.entity.User;

public interface AuthService {

    /**
     * 用户注册。
     * 校验学号唯一性，BCrypt 加密密码，初始化信用积分。
     */
    User register(RegisterRequest request);

    /**
     * 用户登录。
     * 验证凭据，检查账户状态，生成 JWT 令牌。
     */
    TokenResponse login(LoginRequest request);

    /**
     * 获取下一个学号。
     * 基于数据库中最新的2026开头学号自动生成。
     */
    String getNextStudentId();
}

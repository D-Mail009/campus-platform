package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.dto.TokenResponse;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.ConflictException;
import com.campus.lostandfound.exception.UnauthorizedException;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.security.JwtUtil;
import com.campus.lostandfound.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final int defaultCreditScore;

    public AuthServiceImpl(UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            @Value("${app.credit.default-score}") int defaultCreditScore) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.defaultCreditScore = defaultCreditScore;
    }

    @Override
    public User register(RegisterRequest request) {
        // 校验学号/工号唯一性
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, request.getStudentId());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new ConflictException("该学号/工号已被注册");
        }

        User user = new User();
        user.setStudentId(request.getStudentId());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setDepartment(request.getDepartment());
        user.setContact(request.getContact());
        user.setEmail(request.getEmail());
        user.setCreditScore(defaultCreditScore);
        user.setRole("USER");
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }

    @Override
    public TokenResponse login(LoginRequest request) {
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getStudentId, request.getStudentId());
        User user = userMapper.selectOne(wrapper);

        // 验证用户存在且密码正确
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("学号/工号或密码错误");
        }

        // 检查账户状态
        if ("DISABLED".equals(user.getStatus())) {
            throw new UnauthorizedException("账户已被禁用，无法登录");
        }

        System.out.println("User ID: " + user.getId());
        System.out.println("User ID type: " + (user.getId() != null ? user.getId().getClass() : "null"));
        System.out.println("User role: " + user.getRole());

        // 生成 JWT
        String token = jwtUtil.generateToken(user.getId(), user.getStudentId(), user.getRole());

        return new TokenResponse(token, user.getId(), user.getStudentId(), user.getName(), user.getRole());
    }

    @Override
    public String getNextStudentId() {
        String latestId = userMapper.getLatestStudentId();
        if (latestId == null) {
            return "2026001";
        }
        try {
            int number = Integer.parseInt(latestId.substring(4));
            number++;
            return "2026" + String.format("%03d", number);
        } catch (Exception e) {
            return "2026001";
        }
    }
}

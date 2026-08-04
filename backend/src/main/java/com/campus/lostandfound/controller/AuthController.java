package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.TokenResponse;
import com.campus.lostandfound.dto.UserResponse;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public Result<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request);
        return Result.success(UserResponse.fromUser(user));
    }

    @PostMapping("/login")
    public Result<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        System.out.println("Login request received: " + request.getStudentId());
        TokenResponse tokenResponse = authService.login(request);
        System.out.println("Login successful: " + request.getStudentId());
        return Result.success(tokenResponse);
    }

    @GetMapping("/next-student-id")
    public Result<String> getNextStudentId() {
        String nextId = authService.getNextStudentId();
        return Result.success(nextId);
    }
}

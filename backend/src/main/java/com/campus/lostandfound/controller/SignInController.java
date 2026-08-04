package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.service.SignInService;
import com.campus.lostandfound.util.SecurityUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sign-in")
public class SignInController {

    private final SignInService signInService;

    public SignInController(SignInService signInService) {
        this.signInService = signInService;
    }

    @PostMapping
    public Result<Map<String, Object>> signIn() {
        Long userId = SecurityUtils.getCurrentUserId();
        Map<String, Object> result = signInService.signIn(userId);
        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getSignInInfo() {
        Long userId = SecurityUtils.getCurrentUserId();
        Map<String, Object> info = signInService.getSignInInfo(userId);
        return Result.success(info);
    }
}

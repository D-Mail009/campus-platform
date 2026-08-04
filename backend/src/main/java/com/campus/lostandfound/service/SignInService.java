package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.SignInRecord;

import java.util.Map;

/**
 * 签到服务接口
 */
public interface SignInService {

    /**
     * 用户签到
     */
    Map<String, Object> signIn(Long userId);

    /**
     * 获取用户签到信息
     */
    Map<String, Object> getSignInInfo(Long userId);
}

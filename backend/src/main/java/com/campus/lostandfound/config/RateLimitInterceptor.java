package com.campus.lostandfound.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.data.redis.core.StringRedisTemplate;
// import java.time.Duration;

// @Component
// public class RateLimitInterceptor implements HandlerInterceptor {
//
// private static final Logger logger =
// LoggerFactory.getLogger(RateLimitInterceptor.class);
//
// private static final int MAX_REQUESTS_PER_MINUTE = 100;
//
// private final StringRedisTemplate redisTemplate;
//
// @Autowired
// public RateLimitInterceptor(StringRedisTemplate redisTemplate) {
// this.redisTemplate = redisTemplate;
// }
//
// @Override
// public boolean preHandle(HttpServletRequest request, HttpServletResponse
// response, Object handler) throws Exception {
// String ip = getClientIp(request);
// String key = "rate_limit:" + ip;
//
// try {
// Long count = redisTemplate.opsForValue().increment(key);
//
// if (count == null) {
// return true;
// }
//
// if (count == 1) {
// redisTemplate.expire(key, Duration.ofMinutes(1));
// }
//
// if (count > MAX_REQUESTS_PER_MINUTE) {
// logger.warn("Rate limit exceeded for IP: {}", ip);
// response.setStatus(429);
// response.setContentType("application/json;charset=UTF-8");
// response.getWriter().write("{\"code\":429,\"message\":\"请求过于频繁，请稍后再试\"}");
// return false;
// }
//
// return true;
// } catch (Exception e) {
// logger.error("Rate limit check failed: {}", e.getMessage());
// return true;
// }
// }
//
// private String getClientIp(HttpServletRequest request) {
// String ip = request.getHeader("X-Forwarded-For");
// if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
// ip = request.getHeader("Proxy-Client-IP");
// }
// if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
// ip = request.getHeader("WL-Proxy-Client-IP");
// }
// if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
// ip = request.getHeader("HTTP_CLIENT_IP");
// }
// if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
// ip = request.getHeader("HTTP_X_FORWARDED_FOR");
// }
// if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
// ip = request.getRemoteAddr();
// }
// if (ip != null && ip.contains(",")) {
// ip = ip.split(",")[0].trim();
// }
// return ip;
// }
// }

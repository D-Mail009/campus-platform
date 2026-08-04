package com.campus.lostandfound.aspect;

import com.campus.lostandfound.annotation.OperationLog;
import com.campus.lostandfound.mapper.OperationLogMapper;
import com.campus.lostandfound.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogAspect.class);

    private final OperationLogMapper operationLogMapper;
    private final JwtUtil jwtUtil;

    public OperationLogAspect(OperationLogMapper operationLogMapper, JwtUtil jwtUtil) {
        this.operationLogMapper = operationLogMapper;
        this.jwtUtil = jwtUtil;
    }

    @Pointcut("@annotation(operationLog)")
    public void logPointcut(OperationLog operationLog) {
    }

    @Around("logPointcut(operationLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        com.campus.lostandfound.entity.OperationLog log = new com.campus.lostandfound.entity.OperationLog();
        log.setOperation(operationLog.value());
        log.setMethod(joinPoint.getSignature().getName());
        log.setCreatedAt(LocalDateTime.now());

        try {
            Object[] args = joinPoint.getArgs();
            StringBuilder params = new StringBuilder();
            if (args != null && args.length > 0) {
                for (Object arg : args) {
                    if (arg != null && !(arg instanceof HttpServletRequest)) {
                        params.append(arg.toString()).append(",");
                    }
                }
            }
            if (params.length() > 0) {
                params.deleteCharAt(params.length() - 1);
            }
            String paramStr = params.length() > 0 ? params.toString() : "";
            log.setParams(paramStr.length() > 500 ? paramStr.substring(0, 500) : paramStr);

            HttpServletRequest request = getCurrentRequest();
            if (request != null) {
                log.setIp(getClientIp(request));
                log.setUserAgent(request.getHeader("User-Agent"));
            }

            Long userId = getCurrentUserId();
            if (userId != null) {
                log.setUserId(userId);
            }

            Object result = joinPoint.proceed();

            log.setResult("SUCCESS");
            operationLogMapper.insert(log);

            return result;
        } catch (Exception e) {
            log.setResult("FAILED: " + e.getMessage());
            operationLogMapper.insert(log);
            throw e;
        }
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() != null) {
                Object principal = authentication.getPrincipal();
                if (principal instanceof Long) {
                    return (Long) principal;
                } else if (principal instanceof String) {
                    String token = (String) principal;
                    if (token.startsWith("Bearer ")) {
                        token = token.substring(7);
                    }
                    return jwtUtil.getUserIdFromToken(token);
                }
            }
        } catch (Exception e) {
            logger.debug("Failed to get current user ID", e);
        }
        return null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}

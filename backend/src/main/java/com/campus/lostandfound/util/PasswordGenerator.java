package com.campus.lostandfound.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码生成工具 - 用于生成测试数据的BCrypt密码哈希
 */
public class PasswordGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("=== 密码哈希生成器 ===\n");
        
        // 生成 admin123 的哈希
        String adminPassword = "admin123";
        String adminHash = encoder.encode(adminPassword);
        System.out.println("密码: " + adminPassword);
        System.out.println("哈希: " + adminHash);
        System.out.println("验证: " + encoder.matches(adminPassword, adminHash));
        System.out.println();
        
        // 生成 user123 的哈希
        String userPassword = "user123";
        String userHash = encoder.encode(userPassword);
        System.out.println("密码: " + userPassword);
        System.out.println("哈希: " + userHash);
        System.out.println("验证: " + encoder.matches(userPassword, userHash));
        System.out.println();
        
        // 验证现有的哈希
        String existingHash = "$2a$10$dnjYDJEUqTCnDAzfCvZe3e1e8UkjRe/zXU8zFk2BaW.CRlRJVqSc6";
        System.out.println("验证现有哈希:");
        System.out.println("user123 匹配: " + encoder.matches("user123", existingHash));
        System.out.println("admin123 匹配: " + encoder.matches("admin123", existingHash));
    }
}

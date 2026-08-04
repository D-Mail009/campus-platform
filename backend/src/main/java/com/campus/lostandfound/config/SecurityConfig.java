package com.campus.lostandfound.config;

import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.enums.ErrorCode;
import com.campus.lostandfound.security.JwtAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter, ObjectMapper objectMapper) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(this::handleAuthenticationEntryPoint)
                        .accessDeniedHandler(this::handleAccessDenied))
                .authorizeHttpRequests(auth -> auth
                        // 认证相关
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/next-student-id").permitAll()

                        // 测试接口
                        .requestMatchers("/api/test/**").permitAll()

                        // 帖子相关 - GET请求无需认证，POST/PUT需要认证
                        .requestMatchers(HttpMethod.GET, "/api/posts").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/posts/search").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/posts/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/posts/{id}/match-info").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/posts/{postId}/comments").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/posts").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/posts/{id}/images").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/posts/{id}/status").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/posts/{postId}/comments").authenticated()

                        // 二手市场
                        .requestMatchers(HttpMethod.GET, "/api/second-hand/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/second-hand/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/second-hand/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/second-hand/**").authenticated()

                        // 论坛
                        .requestMatchers(HttpMethod.GET, "/api/forum/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/forum/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/forum/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/forum/**").authenticated()

                        // 活动
                        .requestMatchers(HttpMethod.GET, "/api/activity/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/activity/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/activity/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/activity/**").authenticated()

                        // 通知
                        .requestMatchers(HttpMethod.GET, "/api/notifications/**").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/notifications/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/notifications/**").authenticated()

                        // 用户相关 - 需要认证
                        .requestMatchers(HttpMethod.GET, "/api/users/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/**").authenticated()

                        // 认领相关
                        .requestMatchers(HttpMethod.POST, "/api/claims/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/claims/**").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/claims/**").authenticated()

                        // 上传
                        .requestMatchers("/api/upload/**").permitAll()

                        // 识别
                        .requestMatchers("/api/recognition/**").permitAll()

                        // 统计
                        .requestMatchers("/api/statistics/**").permitAll()

                        // 热点统计
                        .requestMatchers("/api/hotspot/**").permitAll()

                        // 图片搜索
                        .requestMatchers("/api/image-search/**").permitAll()

                        // 管理员相关
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // 其他API需要认证
                        .requestMatchers("/api/**").authenticated()

                        // 其他所有请求无需认证
                        .anyRequest().permitAll())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void handleAuthenticationEntryPoint(HttpServletRequest request,
                                                 HttpServletResponse response,
                                                 org.springframework.security.core.AuthenticationException authException) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        Result<Void> result = Result.fail(ErrorCode.UNAUTHORIZED.getCode(), "未授权访问");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    private void handleAccessDenied(HttpServletRequest request,
                                    HttpServletResponse response,
                                    org.springframework.security.access.AccessDeniedException accessDeniedException) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        Result<Void> result = Result.fail(ErrorCode.FORBIDDEN.getCode(), "访问被拒绝");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

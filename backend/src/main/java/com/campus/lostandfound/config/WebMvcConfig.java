package com.campus.lostandfound.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/**
 * Web MVC 配置，用于映射上传文件目录和拦截器。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final UploadPathProvider uploadPathProvider;
    // private final RateLimitInterceptor rateLimitInterceptor;

    public WebMvcConfig(UploadPathProvider uploadPathProvider) {
        this.uploadPathProvider = uploadPathProvider;
        // this.rateLimitInterceptor = rateLimitInterceptor;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadPath = uploadPathProvider.getUploadPath();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // registry.addInterceptor(rateLimitInterceptor)
        // .addPathPatterns("/api/**")
        // .excludePathPatterns(
        // "/api/auth/**",
        // "/api/upload/**"
        // );
    }
}

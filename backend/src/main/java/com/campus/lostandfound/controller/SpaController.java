package com.campus.lostandfound.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

/**
 * SPA 前端路由回退控制器。
 * 当请求不匹配 API 或静态资源时，返回 index.html 以支持 Vue Router history 模式。
 */
@Controller
public class SpaController {

    @GetMapping(value = { "/login", "/register", "/forgot-password", "/publish", "/profile",
            "/my-posts", "/my-comments", "/my-notifications", "/my-favorites", "/admin", "/admin/**",
            "/posts/**", "/second-hand", "/second-hand/**", "/activity", "/activity/**",
            "/forum", "/forum/**", "/recognition", "/search" })
    public String index() {
        return "forward:/index.html";
    }

    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }
}
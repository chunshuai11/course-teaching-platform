package com.tpt.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Vue Router 使用 history 模式，刷新或直接打开前端路由时交给 index.html 处理。
 * 这里只转发页面地址，不拦截 /api/**、/files/** 和 /assets/** 等后端/资源地址。
 */
@Controller
public class SpaForwardController {

    @GetMapping({
            "/login",
            "/dashboard",
            "/profile",
            "/admin/**",
            "/course/**",
            "/class/**",
            "/question/**",
            "/homework/**",
            "/exam/**",
            "/knowledge/**",
            "/experiment/**",
            "/ai/**"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}

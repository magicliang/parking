package com.parking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Web页面控制器
 * 处理静态页面请求，替代Python代理服务
 */
@Controller
public class WebController {

    /**
     * 首页
     */
    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

    /**
     * 测试页面
     */
    @GetMapping("/test")
    public String test() {
        return "forward:/index.html";
    }

    /**
     * 管理页面
     */
    @GetMapping("/admin")
    public String admin() {
        return "forward:/index.html";
    }
}
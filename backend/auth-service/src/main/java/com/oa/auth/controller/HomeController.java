package com.oa.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 首页控制器
 */
@RestController
@RequestMapping("/")
public class HomeController {

    /**
     * 首页欢迎信息
     * @return 欢迎信息
     */
    @GetMapping
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "欢迎使用OA办公系统API");
        response.put("version", "1.0.0");
        response.put("status", "ok");
        response.put("api_base_url", "http://localhost:8081/api");
        
        // 创建endpoints Map
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("auth", "/auth/login");
        endpoints.put("users", "/sys/users");
        endpoints.put("roles", "/sys/roles");
        endpoints.put("permissions", "/sys/permissions");
        endpoints.put("departments", "/sys/departments");
        endpoints.put("approvals", "/approvals");
        endpoints.put("attendance", "/attendance-records");
        endpoints.put("documents", "/documents");
        endpoints.put("workbench", "/workbench");
        response.put("endpoints", endpoints);
        
        // 创建test_account Map
        Map<String, String> testAccount = new HashMap<>();
        testAccount.put("username", "admin");
        testAccount.put("password", "admin123");
        response.put("test_account", testAccount);
        
        return response;
    }
}

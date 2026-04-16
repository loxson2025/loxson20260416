package com.oa.auth.controller;

import com.oa.auth.dto.LoginRequest;
import com.oa.auth.dto.LoginResponse;
import com.oa.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import lombok.Data;
import java.util.Map;
import java.util.HashMap;

/**
     * 认证控制器
     */
    @RestController
    @RequestMapping("/auth")
    public class AuthController {
        
        @Autowired
        private UserService userService;
        
        /**
     * 生成密码哈希值（用于测试）
     * @param password 明文密码
     * @return 哈希后的密码
     */
    @PostMapping("/encode-password")
    public ResponseEntity<?> encodePassword(@RequestBody String password) {
        try {
            String encodedPassword = userService.encodePassword(password);
            return ResponseEntity.ok(encodedPassword);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    
    /**
     * 测试密码哈希值（用于调试）
     * @param request 包含密码和哈希值的请求
     * @return 测试结果
     */
    @PostMapping("/test-password")
    public ResponseEntity<?> testPassword(@RequestBody TestPasswordRequest request) {
        try {
            boolean matches = userService.testPasswordHash(request.getPassword(), request.getHash());
            return ResponseEntity.ok(matches);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
    
    /**
     * 测试密码请求DTO
     */
    @Data
    public static class TestPasswordRequest {
        private String password;
        private String hash;
    }


    /**
     * 用户登录（POST请求）
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = userService.login(loginRequest);
            // 返回令牌和刷新令牌
            Map<String, String> result = new HashMap<>();
            result.put("token", response.getToken());
            result.put("refreshToken", response.getRefreshToken());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }
    
    /**
     * 用户登录（GET请求，返回提示信息）
     * @return 提示信息
     */
    @GetMapping("/login")
    public ResponseEntity<?> loginGet() {
        return ResponseEntity.ok().body("登录接口需要使用POST请求，请提供username和password参数");
    }

    /**
     * 用户登出
     * @param token JWT 令牌
     * @return 登出响应
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        try {
            // 去除 Bearer 前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            userService.logout(token);
            return ResponseEntity.ok("登出成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    /**
     * 刷新令牌
     * @param refreshToken 刷新令牌
     * @return 新的 JWT 令牌
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody RefreshTokenRequest refreshToken) {
        try {
            String newToken = userService.refreshToken(refreshToken.getRefreshToken());
            return ResponseEntity.ok(newToken);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    /**
     * 修改密码
     * @param userId 用户ID
     * @param request 密码修改请求
     * @return 修改响应
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestParam Long userId, @RequestBody ChangePasswordRequest request) {
        try {
            userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok("密码修改成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 重置密码
     * @param request 密码重置请求
     * @return 重置响应
     */
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            userService.resetPassword(request.getUsername(), request.getEmail());
            return ResponseEntity.ok("密码重置链接已发送");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 刷新令牌请求
     */
    static class RefreshTokenRequest {
        private String refreshToken;

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }

    /**
     * 密码修改请求
     */
    static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }

    /**
     * 密码重置请求
     */
    static class ResetPasswordRequest {
        private String username;
        private String email;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}

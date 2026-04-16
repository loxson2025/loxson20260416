package com.oa.auth.dto;

import com.oa.auth.entity.User;
import lombok.Data;

/**
 * 登录响应 DTO
 */
@Data
public class LoginResponse {
    /**
     * JWT 令牌
     */
    private String token;

    /**
     * 刷新令牌
     */
    private String refreshToken;

    /**
     * 用户信息
     */
    private User user;
}

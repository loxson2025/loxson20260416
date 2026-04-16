package com.oa.auth.service;

import com.oa.auth.entity.User;
import com.oa.auth.dto.LoginRequest;
import com.oa.auth.dto.LoginResponse;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 根据用户名获取用户
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 用户登录
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户登出
     * @param token JWT 令牌
     */
    void logout(String token);

    /**
     * 刷新令牌
     * @param refreshToken 刷新令牌
     * @return 新的 JWT 令牌
     */
    String refreshToken(String refreshToken);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 重置密码
     * @param username 用户名
     * @param email 邮箱
     */
    void resetPassword(String username, String email);
    
    /**
     * 生成密码哈希值（用于测试）
     * @param password 明文密码
     * @return 哈希后的密码
     */
    String encodePassword(String password);
    
    /**
     * 测试密码哈希值（用于调试）
     * @param password 明文密码
     * @param hash 哈希值
     * @return 是否匹配
     */
    boolean testPasswordHash(String password, String hash);
}

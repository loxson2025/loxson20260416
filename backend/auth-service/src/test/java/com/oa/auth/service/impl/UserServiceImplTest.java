package com.oa.auth.service.impl;

import com.oa.auth.dto.LoginRequest;
import com.oa.auth.dto.LoginResponse;
import com.oa.auth.entity.User;
import com.oa.auth.repository.UserMapper;
import com.oa.auth.service.UserService;
import com.oa.common.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 用户服务测试
 */
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testLogin_Success() {
        // 准备测试数据
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("123456");

        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        user.setLoginFailureCount(0);

        // 模拟方法调用
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("123456", "encodedPassword")).thenReturn(true);
        when(jwtUtils.generateToken("1")).thenReturn("token");
        when(jwtUtils.generateRefreshToken("1")).thenReturn("refreshToken");

        // 执行测试
        LoginResponse response = userService.login(loginRequest);

        // 验证结果
        assertNotNull(response);
        assertEquals("token", response.getToken());
        assertEquals("refreshToken", response.getRefreshToken());
        assertEquals(user, response.getUser());
    }

    @Test
    void testLogin_UserNotFound() {
        // 准备测试数据
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("nonexistent");
        loginRequest.setPassword("123456");

        // 模拟方法调用
        when(userMapper.selectOne(any())).thenReturn(null);

        // 执行测试
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });

        // 验证结果
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    void testLogin_InvalidPassword() {
        // 准备测试数据
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("wrongPassword");

        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        user.setLoginFailureCount(0);

        // 模拟方法调用
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        // 执行测试
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });

        // 验证结果
        assertEquals("用户名或密码错误", exception.getMessage());
    }

    @Test
    void testLogin_AccountLocked() {
        // 准备测试数据
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("123456");

        User user = new User();
        user.setId(1L);
        user.setUsername("admin");
        user.setPassword("encodedPassword");
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(false);
        user.setCredentialsNonExpired(true);
        user.setLockTime(java.time.LocalDateTime.now());

        // 模拟方法调用
        when(userMapper.selectOne(any())).thenReturn(user);

        // 执行测试
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });

        // 验证结果
        assertEquals("账号已锁定，请30分钟后再试", exception.getMessage());
    }
}

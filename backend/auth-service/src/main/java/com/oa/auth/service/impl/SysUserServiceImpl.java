package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.User;
import com.oa.auth.entity.Role;
import com.oa.auth.entity.UserRole;
import com.oa.auth.repository.UserMapper;
import com.oa.auth.repository.RoleMapper;
import com.oa.auth.repository.UserRoleMapper;
import com.oa.auth.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 系统用户服务实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<UserMapper, User> implements SysUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectList(null);
    }

    @Override
    public List<User> getUsersByDepartmentId(Long departmentId) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getDepartmentId, departmentId);
        return userMapper.selectList(queryWrapper);
    }

    @Override
    public List<User> getUsersByRoleId(Long roleId) {
        // 先查询用户角色关联表，获取用户ID列表
        LambdaQueryWrapper<UserRole> userRoleQueryWrapper = new LambdaQueryWrapper<>();
        userRoleQueryWrapper.eq(UserRole::getRoleId, roleId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleQueryWrapper);

        List<Long> userIds = new ArrayList<>();
        for (UserRole userRole : userRoles) {
            userIds.add(userRole.getUserId());
        }

        // 根据用户ID列表查询用户
        if (userIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.in(User::getId, userIds);
        return userMapper.selectList(userQueryWrapper);
    }

    @Override
    public List<User> searchUsers(String keyword) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(User::getUsername, keyword).or()
                .like(User::getNickname, keyword).or()
                .like(User::getEmail, keyword).or()
                .like(User::getPhone, keyword);
        return userMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public User createUser(User user) {
        // 生成随机密码
        String password = UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(passwordEncoder.encode(password));

        // 设置默认值
        if (user.getEnabled() == null) {
            user.setEnabled(true);
        }
        if (user.getAccountNonExpired() == null) {
            user.setAccountNonExpired(true);
        }
        if (user.getAccountNonLocked() == null) {
            user.setAccountNonLocked(true);
        }
        if (user.getCredentialsNonExpired() == null) {
            user.setCredentialsNonExpired(true);
        }
        if (user.getLoginFailureCount() == null) {
            user.setLoginFailureCount(0);
        }
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userMapper.insert(user);
        return user;
    }

    @Override
    public User updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return user;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        // 删除用户角色关联
        LambdaQueryWrapper<UserRole> userRoleQueryWrapper = new LambdaQueryWrapper<>();
        userRoleQueryWrapper.eq(UserRole::getUserId, id);
        userRoleMapper.delete(userRoleQueryWrapper);

        // 删除用户
        userMapper.deleteById(id);
    }

    @Override
    public User toggleUserStatus(Long id, Boolean enabled) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setEnabled(enabled);
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
        }
        return user;
    }

    @Override
    public List<Role> getUserRoles(Long userId) {
        // 查询用户角色关联表
        LambdaQueryWrapper<UserRole> userRoleQueryWrapper = new LambdaQueryWrapper<>();
        userRoleQueryWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleQueryWrapper);

        List<Long> roleIds = new ArrayList<>();
        for (UserRole userRole : userRoles) {
            roleIds.add(userRole.getRoleId());
        }

        // 根据角色ID列表查询角色
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Role> roleQueryWrapper = new LambdaQueryWrapper<>();
        roleQueryWrapper.in(Role::getId, roleIds);
        return roleMapper.selectList(roleQueryWrapper);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除原有的用户角色关联
        LambdaQueryWrapper<UserRole> userRoleQueryWrapper = new LambdaQueryWrapper<>();
        userRoleQueryWrapper.eq(UserRole::getUserId, userId);
        userRoleMapper.delete(userRoleQueryWrapper);

        // 添加新的用户角色关联
        for (Long roleId : roleIds) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public String resetUserPassword(Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            // 生成随机密码
            String password = UUID.randomUUID().toString().substring(0, 8);
            user.setPassword(passwordEncoder.encode(password));
            user.setPasswordResetTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);
            return password;
        }
        return null;
    }
}

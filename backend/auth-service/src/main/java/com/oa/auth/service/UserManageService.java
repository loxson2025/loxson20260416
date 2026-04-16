package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.User;

import java.util.List;

/**
 * 用户管理服务接口
 */
public interface UserManageService extends IService<User> {

    /**
     * 获取所有用户
     * @return 用户列表
     */
    List<User> getAllUsers();

    /**
     * 根据ID获取用户
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 创建用户
     * @param user 用户信息
     * @return 创建的用户
     */
    User createUser(User user);

    /**
     * 更新用户
     * @param user 用户信息
     * @return 更新后的用户
     */
    User updateUser(User user);

    /**
     * 删除用户
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 根据部门ID获取用户列表
     * @param departmentId 部门ID
     * @return 用户列表
     */
    List<User> getUsersByDepartmentId(Long departmentId);

    /**
     * 启用/禁用用户
     * @param id 用户ID
     * @param enabled 是否启用
     */
    void toggleUserStatus(Long id, Boolean enabled);
}

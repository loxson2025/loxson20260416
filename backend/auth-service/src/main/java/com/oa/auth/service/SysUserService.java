package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.User;
import com.oa.auth.entity.Role;

import java.util.List;

/**
 * 系统用户服务接口
 */
public interface SysUserService extends IService<User> {

    /**
     * 获取所有用户
     * @return 用户列表
     */
    List<User> getAllUsers();

    /**
     * 根据部门ID获取用户
     * @param departmentId 部门ID
     * @return 用户列表
     */
    List<User> getUsersByDepartmentId(Long departmentId);

    /**
     * 根据角色ID获取用户
     * @param roleId 角色ID
     * @return 用户列表
     */
    List<User> getUsersByRoleId(Long roleId);

    /**
     * 搜索用户
     * @param keyword 关键词
     * @return 用户列表
     */
    List<User> searchUsers(String keyword);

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
     * 启用/禁用用户
     * @param id 用户ID
     * @param enabled 是否启用
     * @return 更新后的用户
     */
    User toggleUserStatus(Long id, Boolean enabled);

    /**
     * 获取用户的角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> getUserRoles(Long userId);

    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 重置用户密码
     * @param id 用户ID
     * @return 新密码
     */
    String resetUserPassword(Long id);
}

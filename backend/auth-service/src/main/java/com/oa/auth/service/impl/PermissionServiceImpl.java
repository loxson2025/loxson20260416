package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Permission;
import com.oa.auth.entity.RolePermission;
import com.oa.auth.entity.UserRole;
import com.oa.auth.repository.PermissionMapper;
import com.oa.auth.repository.RolePermissionMapper;
import com.oa.auth.repository.UserRoleMapper;
import com.oa.auth.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Override
    public List<Permission> getAllPermissions() {
        return baseMapper.selectList(null);
    }

    @Override
    public Permission getPermissionById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Permission createPermission(Permission permission) {
        baseMapper.insert(permission);
        return permission;
    }

    @Override
    public Permission updatePermission(Permission permission) {
        baseMapper.updateById(permission);
        return permission;
    }

    @Override
    public void deletePermission(Long id) {
        // 检查权限是否被使用
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getPermissionId, id);
        long count = rolePermissionMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("权限已被使用，无法删除");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        // 先获取角色权限关联
        LambdaQueryWrapper<RolePermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(queryWrapper);

        // 获取权限ID列表
        List<Long> permissionIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .collect(Collectors.toList());

        // 获取权限列表
        if (permissionIds.isEmpty()) {
            return new ArrayList<>();
        }
        return baseMapper.selectBatchIds(permissionIds);
    }

    @Override
    @Transactional
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        // 先删除角色的所有权限
        LambdaQueryWrapper<RolePermission> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(deleteWrapper);

        // 为角色分配新权限
        for (Long permissionId : permissionIds) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(permissionId);
            rolePermissionMapper.insert(rolePermission);
        }
    }

    @Override
    public List<Permission> getPermissionsByUserId(Long userId) {
        // 先获取用户角色关联
        LambdaQueryWrapper<UserRole> userRoleQuery = new LambdaQueryWrapper<>();
        userRoleQuery.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(userRoleQuery);

        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        // 获取角色权限关联
        LambdaQueryWrapper<RolePermission> rolePermissionQuery = new LambdaQueryWrapper<>();
        rolePermissionQuery.in(RolePermission::getRoleId, roleIds);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(rolePermissionQuery);

        if (rolePermissions.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取权限ID列表
        List<Long> permissionIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId)
                .distinct()
                .collect(Collectors.toList());

        // 获取权限列表
        return baseMapper.selectBatchIds(permissionIds);
    }
}

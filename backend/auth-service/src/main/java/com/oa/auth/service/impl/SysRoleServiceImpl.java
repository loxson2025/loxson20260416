package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Role;
import com.oa.auth.entity.Permission;
import com.oa.auth.entity.RolePermission;
import com.oa.auth.repository.RoleMapper;
import com.oa.auth.repository.PermissionMapper;
import com.oa.auth.repository.RolePermissionMapper;
import com.oa.auth.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统角色服务实现
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements SysRoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public List<Role> getAllRoles() {
        return roleMapper.selectList(null);
    }

    @Override
    public List<Role> searchRoles(String keyword) {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Role::getRoleName, keyword).or()
                .like(Role::getRoleCode, keyword).or()
                .like(Role::getDescription, keyword);
        return roleMapper.selectList(queryWrapper);
    }

    @Override
    public Role createRole(Role role) {
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.insert(role);
        return role;
    }

    @Override
    public Role updateRole(Role role) {
        role.setUpdateTime(LocalDateTime.now());
        roleMapper.updateById(role);
        return role;
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        // 删除角色权限关联
        LambdaQueryWrapper<RolePermission> rolePermissionQueryWrapper = new LambdaQueryWrapper<>();
        rolePermissionQueryWrapper.eq(RolePermission::getRoleId, id);
        rolePermissionMapper.delete(rolePermissionQueryWrapper);

        // 删除角色
        roleMapper.deleteById(id);
    }

    @Override
    public List<Permission> getRolePermissions(Long roleId) {
        // 查询角色权限关联表
        LambdaQueryWrapper<RolePermission> rolePermissionQueryWrapper = new LambdaQueryWrapper<>();
        rolePermissionQueryWrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(rolePermissionQueryWrapper);

        List<Long> permissionIds = new ArrayList<>();
        for (RolePermission rolePermission : rolePermissions) {
            permissionIds.add(rolePermission.getPermissionId());
        }

        // 根据权限ID列表查询权限
        if (permissionIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Permission> permissionQueryWrapper = new LambdaQueryWrapper<>();
        permissionQueryWrapper.in(Permission::getId, permissionIds);
        return permissionMapper.selectList(permissionQueryWrapper);
    }

    @Override
    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有的角色权限关联
        LambdaQueryWrapper<RolePermission> rolePermissionQueryWrapper = new LambdaQueryWrapper<>();
        rolePermissionQueryWrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(rolePermissionQueryWrapper);

        // 添加新的角色权限关联
        for (Long permissionId : permissionIds) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setRoleId(roleId);
            rolePermission.setPermissionId(permissionId);
            rolePermissionMapper.insert(rolePermission);
        }
    }
}

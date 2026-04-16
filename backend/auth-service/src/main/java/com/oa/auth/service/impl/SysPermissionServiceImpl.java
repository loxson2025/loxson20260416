package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Permission;
import com.oa.auth.repository.PermissionMapper;
import com.oa.auth.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统权限服务实现
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements SysPermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    @Override
    public List<Permission> getAllPermissions() {
        return permissionMapper.selectList(null);
    }

    @Override
    public List<Permission> getPermissionsByModule(String moduleName) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getModuleName, moduleName);
        return permissionMapper.selectList(queryWrapper);
    }

    @Override
    public List<Permission> searchPermissions(String keyword) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Permission::getPermissionName, keyword).or()
                .like(Permission::getPermissionCode, keyword).or()
                .like(Permission::getModuleName, keyword).or()
                .like(Permission::getDescription, keyword);
        return permissionMapper.selectList(queryWrapper);
    }

    @Override
    public Permission createPermission(Permission permission) {
        permission.setCreateTime(LocalDateTime.now());
        permission.setUpdateTime(LocalDateTime.now());
        permissionMapper.insert(permission);
        return permission;
    }

    @Override
    public Permission updatePermission(Permission permission) {
        permission.setUpdateTime(LocalDateTime.now());
        permissionMapper.updateById(permission);
        return permission;
    }

    @Override
    public void deletePermission(Long id) {
        permissionMapper.deleteById(id);
    }
}

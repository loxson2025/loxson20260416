package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Role;
import com.oa.auth.entity.UserRole;
import com.oa.auth.repository.RoleMapper;
import com.oa.auth.repository.UserRoleMapper;
import com.oa.auth.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Override
    public List<Role> getAllRoles() {
        return baseMapper.selectList(null);
    }

    @Override
    public Role getRoleById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Role createRole(Role role) {
        baseMapper.insert(role);
        return role;
    }

    @Override
    public Role updateRole(Role role) {
        baseMapper.updateById(role);
        return role;
    }

    @Override
    public void deleteRole(Long id) {
        // 检查角色是否被使用
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getRoleId, id);
        long count = userRoleMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("角色已被使用，无法删除");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        // 先获取用户角色关联
        LambdaQueryWrapper<UserRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(queryWrapper);

        // 获取角色ID列表
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());

        // 获取角色列表
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        return baseMapper.selectBatchIds(roleIds);
    }

    @Override
    @Transactional
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        // 先删除用户的所有角色
        LambdaQueryWrapper<UserRole> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRole::getUserId, userId);
        userRoleMapper.delete(deleteWrapper);

        // 为用户分配新角色
        for (Long roleId : roleIds) {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        }
    }
}

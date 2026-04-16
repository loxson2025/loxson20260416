package com.oa.auth.controller;

import com.oa.auth.entity.Role;
import com.oa.auth.entity.Permission;
import com.oa.auth.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色控制器
 */
@RestController
@RequestMapping("/sys/roles")
public class SysRoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 获取所有角色
     * @return 角色列表
     */
    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = sysRoleService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    /**
     * 搜索角色
     * @param keyword 关键词
     * @return 角色列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<Role>> searchRoles(@RequestParam String keyword) {
        List<Role> roles = sysRoleService.searchRoles(keyword);
        return ResponseEntity.ok(roles);
    }

    /**
     * 获取角色详情
     * @param id 角色ID
     * @return 角色详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getRoleById(@PathVariable Long id) {
        try {
            Role role = sysRoleService.getById(id);
            if (role != null) {
                return ResponseEntity.ok(role);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("角色不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 创建角色
     * @param role 角色信息
     * @return 创建的角色
     */
    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody Role role) {
        try {
            Role createdRole = sysRoleService.createRole(role);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRole);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新角色
     * @param id 角色ID
     * @param role 角色信息
     * @return 更新后的角色
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @RequestBody Role role) {
        try {
            role.setId(id);
            Role updatedRole = sysRoleService.updateRole(role);
            return ResponseEntity.ok(updatedRole);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除角色
     * @param id 角色ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Long id) {
        try {
            sysRoleService.deleteRole(id);
            return ResponseEntity.ok("角色删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 获取角色的权限列表
     * @param roleId 角色ID
     * @return 权限列表
     */
    @GetMapping("/{roleId}/permissions")
    public ResponseEntity<List<Permission>> getRolePermissions(@PathVariable Long roleId) {
        List<Permission> permissions = sysRoleService.getRolePermissions(roleId);
        return ResponseEntity.ok(permissions);
    }

    /**
     * 为角色分配权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 分配结果
     */
    @PutMapping("/{roleId}/permissions")
    public ResponseEntity<?> assignPermissions(@PathVariable Long roleId, @RequestBody List<Long> permissionIds) {
        try {
            sysRoleService.assignPermissions(roleId, permissionIds);
            return ResponseEntity.ok("权限分配成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

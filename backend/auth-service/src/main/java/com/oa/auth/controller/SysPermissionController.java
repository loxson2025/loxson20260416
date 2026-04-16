package com.oa.auth.controller;

import com.oa.auth.entity.Permission;
import com.oa.auth.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统权限控制器
 */
@RestController
@RequestMapping("/sys/permissions")
public class SysPermissionController {

    @Autowired
    private SysPermissionService sysPermissionService;

    /**
     * 获取所有权限
     * @return 权限列表
     */
    @GetMapping
    public ResponseEntity<List<Permission>> getAllPermissions() {
        List<Permission> permissions = sysPermissionService.getAllPermissions();
        return ResponseEntity.ok(permissions);
    }

    /**
     * 根据模块获取权限
     * @param moduleName 模块名称
     * @return 权限列表
     */
    @GetMapping("/module/{moduleName}")
    public ResponseEntity<List<Permission>> getPermissionsByModule(@PathVariable String moduleName) {
        List<Permission> permissions = sysPermissionService.getPermissionsByModule(moduleName);
        return ResponseEntity.ok(permissions);
    }

    /**
     * 搜索权限
     * @param keyword 关键词
     * @return 权限列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<Permission>> searchPermissions(@RequestParam String keyword) {
        List<Permission> permissions = sysPermissionService.searchPermissions(keyword);
        return ResponseEntity.ok(permissions);
    }

    /**
     * 获取权限详情
     * @param id 权限ID
     * @return 权限详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPermissionById(@PathVariable Long id) {
        try {
            Permission permission = sysPermissionService.getById(id);
            if (permission != null) {
                return ResponseEntity.ok(permission);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("权限不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 创建权限
     * @param permission 权限信息
     * @return 创建的权限
     */
    @PostMapping
    public ResponseEntity<?> createPermission(@RequestBody Permission permission) {
        try {
            Permission createdPermission = sysPermissionService.createPermission(permission);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPermission);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新权限
     * @param id 权限ID
     * @param permission 权限信息
     * @return 更新后的权限
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePermission(@PathVariable Long id, @RequestBody Permission permission) {
        try {
            permission.setId(id);
            Permission updatedPermission = sysPermissionService.updatePermission(permission);
            return ResponseEntity.ok(updatedPermission);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除权限
     * @param id 权限ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePermission(@PathVariable Long id) {
        try {
            sysPermissionService.deletePermission(id);
            return ResponseEntity.ok("权限删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

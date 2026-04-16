package com.oa.auth.controller;

import com.oa.auth.entity.DocumentPermission;
import com.oa.auth.service.DocumentPermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文档权限控制器
 */
@RestController
@RequestMapping("/documents/permissions")
public class DocumentPermissionController {

    @Autowired
    private DocumentPermissionService documentPermissionService;

    /**
     * 获取所有文档权限
     * @return 文档权限列表
     */
    @GetMapping
    public ResponseEntity<List<DocumentPermission>> getAllDocumentPermissions() {
        List<DocumentPermission> permissions = documentPermissionService.list();
        return ResponseEntity.ok(permissions);
    }

    /**
     * 获取文档的所有权限
     * @param documentId 文档ID
     * @return 文档权限列表
     */
    @GetMapping("/document/{documentId}")
    public ResponseEntity<List<DocumentPermission>> getPermissionsByDocumentId(@PathVariable Long documentId) {
        List<DocumentPermission> permissions = documentPermissionService.getPermissionsByDocumentId(documentId);
        return ResponseEntity.ok(permissions);
    }

    /**
     * 获取用户对文档的权限
     * @param documentId 文档ID
     * @param userId 用户ID
     * @return 文档权限列表
     */
    @GetMapping("/document/{documentId}/user/{userId}")
    public ResponseEntity<List<DocumentPermission>> getPermissionsByDocumentIdAndUserId(@PathVariable Long documentId, @PathVariable Long userId) {
        List<DocumentPermission> permissions = documentPermissionService.getPermissionsByDocumentIdAndUserId(documentId, userId);
        return ResponseEntity.ok(permissions);
    }

    /**
     * 获取角色对文档的权限
     * @param documentId 文档ID
     * @param roleId 角色ID
     * @return 文档权限列表
     */
    @GetMapping("/document/{documentId}/role/{roleId}")
    public ResponseEntity<List<DocumentPermission>> getPermissionsByDocumentIdAndRoleId(@PathVariable Long documentId, @PathVariable Long roleId) {
        List<DocumentPermission> permissions = documentPermissionService.getPermissionsByDocumentIdAndRoleId(documentId, roleId);
        return ResponseEntity.ok(permissions);
    }

    /**
     * 创建文档权限
     * @param documentPermission 文档权限信息
     * @return 创建的文档权限
     */
    @PostMapping
    public ResponseEntity<?> createDocumentPermission(@RequestBody DocumentPermission documentPermission) {
        try {
            DocumentPermission createdPermission = documentPermissionService.createDocumentPermission(documentPermission);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPermission);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除文档权限
     * @param id 权限ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocumentPermission(@PathVariable Long id) {
        try {
            documentPermissionService.deleteDocumentPermission(id);
            return ResponseEntity.ok("文档权限删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除文档的所有权限
     * @param documentId 文档ID
     * @return 删除结果
     */
    @DeleteMapping("/document/{documentId}")
    public ResponseEntity<?> deletePermissionsByDocumentId(@PathVariable Long documentId) {
        try {
            documentPermissionService.deletePermissionsByDocumentId(documentId);
            return ResponseEntity.ok("文档所有权限删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 检查用户是否有文档的指定权限
     * @param documentId 文档ID
     * @param userId 用户ID
     * @param permissionType 权限类型
     * @return 是否有权限
     */
    @GetMapping("/check")
    public ResponseEntity<Boolean> checkUserPermission(@RequestParam Long documentId, @RequestParam Long userId, @RequestParam String permissionType) {
        boolean hasPermission = documentPermissionService.checkUserPermission(documentId, userId, permissionType);
        return ResponseEntity.ok(hasPermission);
    }
}

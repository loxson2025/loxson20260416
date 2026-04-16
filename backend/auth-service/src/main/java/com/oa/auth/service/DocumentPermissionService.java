package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.DocumentPermission;

import java.util.List;

/**
 * 文档权限服务接口
 */
public interface DocumentPermissionService extends IService<DocumentPermission> {

    /**
     * 获取文档的所有权限
     * @param documentId 文档ID
     * @return 文档权限列表
     */
    List<DocumentPermission> getPermissionsByDocumentId(Long documentId);

    /**
     * 获取用户对文档的权限
     * @param documentId 文档ID
     * @param userId 用户ID
     * @return 文档权限列表
     */
    List<DocumentPermission> getPermissionsByDocumentIdAndUserId(Long documentId, Long userId);

    /**
     * 获取角色对文档的权限
     * @param documentId 文档ID
     * @param roleId 角色ID
     * @return 文档权限列表
     */
    List<DocumentPermission> getPermissionsByDocumentIdAndRoleId(Long documentId, Long roleId);

    /**
     * 创建文档权限
     * @param documentPermission 文档权限信息
     * @return 创建的文档权限
     */
    DocumentPermission createDocumentPermission(DocumentPermission documentPermission);

    /**
     * 删除文档权限
     * @param id 权限ID
     */
    void deleteDocumentPermission(Long id);

    /**
     * 删除文档的所有权限
     * @param documentId 文档ID
     */
    void deletePermissionsByDocumentId(Long documentId);

    /**
     * 检查用户是否有文档的指定权限
     * @param documentId 文档ID
     * @param userId 用户ID
     * @param permissionType 权限类型
     * @return 是否有权限
     */
    boolean checkUserPermission(Long documentId, Long userId, String permissionType);
}

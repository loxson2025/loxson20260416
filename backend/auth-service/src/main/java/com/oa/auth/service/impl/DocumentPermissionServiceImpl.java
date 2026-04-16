package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.DocumentPermission;
import com.oa.auth.repository.DocumentPermissionMapper;
import com.oa.auth.service.DocumentPermissionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文档权限服务实现
 */
@Service
public class DocumentPermissionServiceImpl extends ServiceImpl<DocumentPermissionMapper, DocumentPermission> implements DocumentPermissionService {

    @Override
    public List<DocumentPermission> getPermissionsByDocumentId(Long documentId) {
        LambdaQueryWrapper<DocumentPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentPermission::getDocumentId, documentId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<DocumentPermission> getPermissionsByDocumentIdAndUserId(Long documentId, Long userId) {
        LambdaQueryWrapper<DocumentPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentPermission::getDocumentId, documentId);
        queryWrapper.eq(DocumentPermission::getUserId, userId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<DocumentPermission> getPermissionsByDocumentIdAndRoleId(Long documentId, Long roleId) {
        LambdaQueryWrapper<DocumentPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentPermission::getDocumentId, documentId);
        queryWrapper.eq(DocumentPermission::getRoleId, roleId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public DocumentPermission createDocumentPermission(DocumentPermission documentPermission) {
        documentPermission.setCreateTime(LocalDateTime.now());
        baseMapper.insert(documentPermission);
        return documentPermission;
    }

    @Override
    public void deleteDocumentPermission(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void deletePermissionsByDocumentId(Long documentId) {
        LambdaQueryWrapper<DocumentPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentPermission::getDocumentId, documentId);
        baseMapper.delete(queryWrapper);
    }

    @Override
    public boolean checkUserPermission(Long documentId, Long userId, String permissionType) {
        // 检查用户是否是文档的创建者
        // 这里需要查询Document表，暂时简化实现
        // 实际应该注入DocumentService来查询
        
        // 检查用户是否有直接权限
        LambdaQueryWrapper<DocumentPermission> userQueryWrapper = new LambdaQueryWrapper<>();
        userQueryWrapper.eq(DocumentPermission::getDocumentId, documentId);
        userQueryWrapper.eq(DocumentPermission::getUserId, userId);
        userQueryWrapper.eq(DocumentPermission::getPermissionType, permissionType);
        List<DocumentPermission> userPermissions = baseMapper.selectList(userQueryWrapper);
        if (!userPermissions.isEmpty()) {
            return true;
        }

        // 检查用户所属角色是否有权限
        // 这里需要查询用户的角色，暂时简化实现
        // 实际应该注入UserService来查询用户角色
        
        return false;
    }
}

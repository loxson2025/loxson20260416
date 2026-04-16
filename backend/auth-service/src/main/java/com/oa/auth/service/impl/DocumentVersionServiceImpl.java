package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.DocumentVersion;
import com.oa.auth.repository.DocumentVersionMapper;
import com.oa.auth.service.DocumentVersionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文档版本服务实现
 */
@Service
public class DocumentVersionServiceImpl extends ServiceImpl<DocumentVersionMapper, DocumentVersion> implements DocumentVersionService {

    @Override
    public List<DocumentVersion> getVersionsByDocumentId(Long documentId) {
        LambdaQueryWrapper<DocumentVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentVersion::getDocumentId, documentId);
        queryWrapper.orderByDesc(DocumentVersion::getVersionNum);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public DocumentVersion getLatestVersionByDocumentId(Long documentId) {
        LambdaQueryWrapper<DocumentVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentVersion::getDocumentId, documentId);
        queryWrapper.orderByDesc(DocumentVersion::getVersionNum);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public DocumentVersion getVersionByDocumentIdAndVersionNum(Long documentId, Integer versionNum) {
        LambdaQueryWrapper<DocumentVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentVersion::getDocumentId, documentId);
        queryWrapper.eq(DocumentVersion::getVersionNum, versionNum);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public DocumentVersion createDocumentVersion(DocumentVersion documentVersion) {
        // 计算版本号
        DocumentVersion latestVersion = getLatestVersionByDocumentId(documentVersion.getDocumentId());
        if (latestVersion != null) {
            documentVersion.setVersionNum(latestVersion.getVersionNum() + 1);
        } else {
            documentVersion.setVersionNum(1);
        }
        documentVersion.setCreateTime(LocalDateTime.now());
        baseMapper.insert(documentVersion);
        return documentVersion;
    }

    @Override
    public void deleteDocumentVersion(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void deleteVersionsByDocumentId(Long documentId) {
        LambdaQueryWrapper<DocumentVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentVersion::getDocumentId, documentId);
        baseMapper.delete(queryWrapper);
    }
}

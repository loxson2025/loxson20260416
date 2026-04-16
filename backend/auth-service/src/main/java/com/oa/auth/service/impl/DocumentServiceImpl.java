package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Document;
import com.oa.auth.repository.DocumentMapper;
import com.oa.auth.service.DocumentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文档服务实现
 */
@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    @Override
    public List<Document> getAllDocuments() {
        return baseMapper.selectList(null);
    }

    @Override
    public List<Document> getDocumentsByUserId(Long userId) {
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Document::getCreatorId, userId);
        queryWrapper.orderByDesc(Document::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Document> getDocumentsByCategoryId(Long categoryId) {
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Document::getCategoryId, categoryId);
        queryWrapper.orderByDesc(Document::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Document> getDocumentsByStatus(String status) {
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Document::getStatus, status);
        queryWrapper.orderByDesc(Document::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Document> searchDocuments(String keyword) {
        LambdaQueryWrapper<Document> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Document::getTitle, keyword).or()
                .like(Document::getDescription, keyword);
        queryWrapper.orderByDesc(Document::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Document createDocument(Document document) {
        // 设置默认值
        if (document.getStatus() == null) {
            document.setStatus("ACTIVE");
        }
        if (document.getViewCount() == null) {
            document.setViewCount(0);
        }
        if (document.getDownloadCount() == null) {
            document.setDownloadCount(0);
        }
        document.setCreateTime(LocalDateTime.now());
        document.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(document);
        return document;
    }

    @Override
    public Document updateDocument(Document document) {
        document.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(document);
        return document;
    }

    @Override
    public void deleteDocument(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Document archiveDocument(Long id) {
        Document document = baseMapper.selectById(id);
        if (document != null) {
            document.setStatus("ARCHIVED");
            document.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(document);
        }
        return document;
    }

    @Override
    public Document restoreDocument(Long id) {
        Document document = baseMapper.selectById(id);
        if (document != null) {
            document.setStatus("ACTIVE");
            document.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(document);
        }
        return document;
    }

    @Override
    public void incrementViewCount(Long id) {
        Document document = baseMapper.selectById(id);
        if (document != null) {
            document.setViewCount(document.getViewCount() + 1);
            baseMapper.updateById(document);
        }
    }

    @Override
    public void incrementDownloadCount(Long id) {
        Document document = baseMapper.selectById(id);
        if (document != null) {
            document.setDownloadCount(document.getDownloadCount() + 1);
            baseMapper.updateById(document);
        }
    }
}

package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.DocumentCategory;
import com.oa.auth.repository.DocumentCategoryMapper;
import com.oa.auth.service.DocumentCategoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档分类服务实现
 */
@Service
public class DocumentCategoryServiceImpl extends ServiceImpl<DocumentCategoryMapper, DocumentCategory> implements DocumentCategoryService {

    @Override
    public List<DocumentCategory> getAllDocumentCategories() {
        return baseMapper.selectList(null);
    }

    @Override
    public List<DocumentCategory> getEnabledDocumentCategories() {
        LambdaQueryWrapper<DocumentCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentCategory::getIsEnabled, true);
        queryWrapper.orderByAsc(DocumentCategory::getOrderNum);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<DocumentCategory> getDocumentCategoryTree() {
        List<DocumentCategory> categories = getEnabledDocumentCategories();
        Map<Long, DocumentCategory> categoryMap = new HashMap<>();
        List<DocumentCategory> rootCategories = new ArrayList<>();

        // 构建分类映射
        for (DocumentCategory category : categories) {
            category.setChildren(new ArrayList<>());
            categoryMap.put(category.getId(), category);
        }

        // 构建分类树
        for (DocumentCategory category : categories) {
            if (category.getParentId() == null) {
                rootCategories.add(category);
            } else {
                DocumentCategory parent = categoryMap.get(category.getParentId());
                if (parent != null) {
                    parent.getChildren().add(category);
                }
            }
        }

        return rootCategories;
    }

    @Override
    public List<DocumentCategory> getChildDocumentCategories(Long parentId) {
        LambdaQueryWrapper<DocumentCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DocumentCategory::getParentId, parentId);
        queryWrapper.eq(DocumentCategory::getIsEnabled, true);
        queryWrapper.orderByAsc(DocumentCategory::getOrderNum);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public DocumentCategory createDocumentCategory(DocumentCategory documentCategory) {
        // 设置默认值
        if (documentCategory.getOrderNum() == null) {
            documentCategory.setOrderNum(0);
        }
        if (documentCategory.getIsEnabled() == null) {
            documentCategory.setIsEnabled(true);
        }
        documentCategory.setCreateTime(LocalDateTime.now());
        documentCategory.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(documentCategory);
        return documentCategory;
    }

    @Override
    public DocumentCategory updateDocumentCategory(DocumentCategory documentCategory) {
        documentCategory.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(documentCategory);
        return documentCategory;
    }

    @Override
    public void deleteDocumentCategory(Long id) {
        // 检查是否有子分类
        List<DocumentCategory> childCategories = getChildDocumentCategories(id);
        if (!childCategories.isEmpty()) {
            throw new RuntimeException("该分类下存在子分类，无法删除");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public DocumentCategory toggleDocumentCategoryStatus(Long id, Boolean enabled) {
        DocumentCategory documentCategory = baseMapper.selectById(id);
        if (documentCategory != null) {
            documentCategory.setIsEnabled(enabled);
            documentCategory.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(documentCategory);
        }
        return documentCategory;
    }
}

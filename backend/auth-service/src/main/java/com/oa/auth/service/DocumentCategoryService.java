package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.DocumentCategory;

import java.util.List;

/**
 * 文档分类服务接口
 */
public interface DocumentCategoryService extends IService<DocumentCategory> {

    /**
     * 获取所有文档分类
     * @return 文档分类列表
     */
    List<DocumentCategory> getAllDocumentCategories();

    /**
     * 获取所有启用的文档分类
     * @return 文档分类列表
     */
    List<DocumentCategory> getEnabledDocumentCategories();

    /**
     * 获取文档分类树
     * @return 文档分类树
     */
    List<DocumentCategory> getDocumentCategoryTree();

    /**
     * 获取子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<DocumentCategory> getChildDocumentCategories(Long parentId);

    /**
     * 创建文档分类
     * @param documentCategory 文档分类信息
     * @return 创建的文档分类
     */
    DocumentCategory createDocumentCategory(DocumentCategory documentCategory);

    /**
     * 更新文档分类
     * @param documentCategory 文档分类信息
     * @return 更新后的文档分类
     */
    DocumentCategory updateDocumentCategory(DocumentCategory documentCategory);

    /**
     * 删除文档分类
     * @param id 文档分类ID
     */
    void deleteDocumentCategory(Long id);

    /**
     * 启用/禁用文档分类
     * @param id 文档分类ID
     * @param enabled 是否启用
     * @return 更新后的文档分类
     */
    DocumentCategory toggleDocumentCategoryStatus(Long id, Boolean enabled);
}

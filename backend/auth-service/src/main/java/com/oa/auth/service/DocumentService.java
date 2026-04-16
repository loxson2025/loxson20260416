package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.Document;

import java.util.List;

/**
 * 文档服务接口
 */
public interface DocumentService extends IService<Document> {

    /**
     * 获取所有文档
     * @return 文档列表
     */
    List<Document> getAllDocuments();

    /**
     * 获取用户的文档列表
     * @param userId 用户ID
     * @return 文档列表
     */
    List<Document> getDocumentsByUserId(Long userId);

    /**
     * 获取分类下的文档列表
     * @param categoryId 分类ID
     * @return 文档列表
     */
    List<Document> getDocumentsByCategoryId(Long categoryId);

    /**
     * 根据状态获取文档列表
     * @param status 状态
     * @return 文档列表
     */
    List<Document> getDocumentsByStatus(String status);

    /**
     * 搜索文档
     * @param keyword 关键词
     * @return 文档列表
     */
    List<Document> searchDocuments(String keyword);

    /**
     * 创建文档
     * @param document 文档信息
     * @return 创建的文档
     */
    Document createDocument(Document document);

    /**
     * 更新文档
     * @param document 文档信息
     * @return 更新后的文档
     */
    Document updateDocument(Document document);

    /**
     * 删除文档
     * @param id 文档ID
     */
    void deleteDocument(Long id);

    /**
     * 归档文档
     * @param id 文档ID
     * @return 更新后的文档
     */
    Document archiveDocument(Long id);

    /**
     * 恢复文档
     * @param id 文档ID
     * @return 更新后的文档
     */
    Document restoreDocument(Long id);

    /**
     * 增加浏览次数
     * @param id 文档ID
     */
    void incrementViewCount(Long id);

    /**
     * 增加下载次数
     * @param id 文档ID
     */
    void incrementDownloadCount(Long id);
}

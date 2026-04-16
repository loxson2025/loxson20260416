package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.DocumentVersion;

import java.util.List;

/**
 * 文档版本服务接口
 */
public interface DocumentVersionService extends IService<DocumentVersion> {

    /**
     * 获取文档的所有版本
     * @param documentId 文档ID
     * @return 文档版本列表
     */
    List<DocumentVersion> getVersionsByDocumentId(Long documentId);

    /**
     * 获取文档的最新版本
     * @param documentId 文档ID
     * @return 文档版本
     */
    DocumentVersion getLatestVersionByDocumentId(Long documentId);

    /**
     * 获取文档的指定版本
     * @param documentId 文档ID
     * @param versionNum 版本号
     * @return 文档版本
     */
    DocumentVersion getVersionByDocumentIdAndVersionNum(Long documentId, Integer versionNum);

    /**
     * 创建文档版本
     * @param documentVersion 文档版本信息
     * @return 创建的文档版本
     */
    DocumentVersion createDocumentVersion(DocumentVersion documentVersion);

    /**
     * 删除文档版本
     * @param id 版本ID
     */
    void deleteDocumentVersion(Long id);

    /**
     * 删除文档的所有版本
     * @param documentId 文档ID
     */
    void deleteVersionsByDocumentId(Long documentId);
}

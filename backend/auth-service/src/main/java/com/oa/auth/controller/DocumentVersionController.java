package com.oa.auth.controller;

import com.oa.auth.entity.DocumentVersion;
import com.oa.auth.service.DocumentVersionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文档版本控制器
 */
@RestController
@RequestMapping("/documents/versions")
public class DocumentVersionController {

    @Autowired
    private DocumentVersionService documentVersionService;

    /**
     * 获取所有文档版本
     * @return 文档版本列表
     */
    @GetMapping
    public ResponseEntity<List<DocumentVersion>> getAllDocumentVersions() {
        List<DocumentVersion> versions = documentVersionService.list();
        return ResponseEntity.ok(versions);
    }

    /**
     * 获取文档的所有版本
     * @param documentId 文档ID
     * @return 文档版本列表
     */
    @GetMapping("/document/{documentId}")
    public ResponseEntity<List<DocumentVersion>> getVersionsByDocumentId(@PathVariable Long documentId) {
        List<DocumentVersion> versions = documentVersionService.getVersionsByDocumentId(documentId);
        return ResponseEntity.ok(versions);
    }

    /**
     * 获取文档的最新版本
     * @param documentId 文档ID
     * @return 文档版本
     */
    @GetMapping("/document/{documentId}/latest")
    public ResponseEntity<DocumentVersion> getLatestVersionByDocumentId(@PathVariable Long documentId) {
        DocumentVersion version = documentVersionService.getLatestVersionByDocumentId(documentId);
        return ResponseEntity.ok(version);
    }

    /**
     * 获取文档的指定版本
     * @param documentId 文档ID
     * @param versionNum 版本号
     * @return 文档版本
     */
    @GetMapping("/document/{documentId}/version/{versionNum}")
    public ResponseEntity<DocumentVersion> getVersionByDocumentIdAndVersionNum(@PathVariable Long documentId, @PathVariable Integer versionNum) {
        DocumentVersion version = documentVersionService.getVersionByDocumentIdAndVersionNum(documentId, versionNum);
        return ResponseEntity.ok(version);
    }

    /**
     * 创建文档版本
     * @param documentVersion 文档版本信息
     * @return 创建的文档版本
     */
    @PostMapping
    public ResponseEntity<?> createDocumentVersion(@RequestBody DocumentVersion documentVersion) {
        try {
            DocumentVersion createdVersion = documentVersionService.createDocumentVersion(documentVersion);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdVersion);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除文档版本
     * @param id 版本ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocumentVersion(@PathVariable Long id) {
        try {
            documentVersionService.deleteDocumentVersion(id);
            return ResponseEntity.ok("文档版本删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除文档的所有版本
     * @param documentId 文档ID
     * @return 删除结果
     */
    @DeleteMapping("/document/{documentId}")
    public ResponseEntity<?> deleteVersionsByDocumentId(@PathVariable Long documentId) {
        try {
            documentVersionService.deleteVersionsByDocumentId(documentId);
            return ResponseEntity.ok("文档所有版本删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

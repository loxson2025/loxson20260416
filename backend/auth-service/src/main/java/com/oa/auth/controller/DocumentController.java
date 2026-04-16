package com.oa.auth.controller;

import com.oa.auth.entity.Document;
import com.oa.auth.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文档控制器
 */
@RestController
@RequestMapping("/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    /**
     * 获取所有文档
     * @return 文档列表
     */
    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        List<Document> documents = documentService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    /**
     * 获取用户的文档列表
     * @param userId 用户ID
     * @return 文档列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Document>> getDocumentsByUserId(@PathVariable Long userId) {
        List<Document> documents = documentService.getDocumentsByUserId(userId);
        return ResponseEntity.ok(documents);
    }

    /**
     * 获取分类下的文档列表
     * @param categoryId 分类ID
     * @return 文档列表
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Document>> getDocumentsByCategoryId(@PathVariable Long categoryId) {
        List<Document> documents = documentService.getDocumentsByCategoryId(categoryId);
        return ResponseEntity.ok(documents);
    }

    /**
     * 根据状态获取文档列表
     * @param status 状态
     * @return 文档列表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Document>> getDocumentsByStatus(@PathVariable String status) {
        List<Document> documents = documentService.getDocumentsByStatus(status);
        return ResponseEntity.ok(documents);
    }

    /**
     * 搜索文档
     * @param keyword 关键词
     * @return 文档列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<Document>> searchDocuments(@RequestParam String keyword) {
        List<Document> documents = documentService.searchDocuments(keyword);
        return ResponseEntity.ok(documents);
    }

    /**
     * 获取文档详情
     * @param id 文档ID
     * @return 文档详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getDocumentById(@PathVariable Long id) {
        try {
            Document document = documentService.getById(id);
            if (document != null) {
                // 增加浏览次数
                documentService.incrementViewCount(id);
                return ResponseEntity.ok(document);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("文档不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 创建文档
     * @param document 文档信息
     * @return 创建的文档
     */
    @PostMapping
    public ResponseEntity<?> createDocument(@RequestBody Document document) {
        try {
            Document createdDocument = documentService.createDocument(document);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdDocument);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新文档
     * @param id 文档ID
     * @param document 文档信息
     * @return 更新后的文档
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDocument(@PathVariable Long id, @RequestBody Document document) {
        try {
            document.setId(id);
            Document updatedDocument = documentService.updateDocument(document);
            return ResponseEntity.ok(updatedDocument);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除文档
     * @param id 文档ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocument(@PathVariable Long id) {
        try {
            documentService.deleteDocument(id);
            return ResponseEntity.ok("文档删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 归档文档
     * @param id 文档ID
     * @return 归档后的文档
     */
    @PutMapping("/{id}/archive")
    public ResponseEntity<?> archiveDocument(@PathVariable Long id) {
        try {
            Document document = documentService.archiveDocument(id);
            return ResponseEntity.ok(document);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 恢复文档
     * @param id 文档ID
     * @return 恢复后的文档
     */
    @PutMapping("/{id}/restore")
    public ResponseEntity<?> restoreDocument(@PathVariable Long id) {
        try {
            Document document = documentService.restoreDocument(id);
            return ResponseEntity.ok(document);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 下载文档
     * @param id 文档ID
     * @return 下载结果
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadDocument(@PathVariable Long id) {
        try {
            Document document = documentService.getById(id);
            if (document != null) {
                // 增加下载次数
                documentService.incrementDownloadCount(id);
                // 实际项目中应该返回文件流
                // 这里简化处理，返回文件路径
                return ResponseEntity.ok("文件路径: " + document.getFilePath());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("文档不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

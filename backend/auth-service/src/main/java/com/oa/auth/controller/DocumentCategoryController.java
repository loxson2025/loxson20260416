package com.oa.auth.controller;

import com.oa.auth.entity.DocumentCategory;
import com.oa.auth.service.DocumentCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文档分类控制器
 */
@RestController
@RequestMapping("/documents/categories")
public class DocumentCategoryController {

    @Autowired
    private DocumentCategoryService documentCategoryService;

    /**
     * 获取所有文档分类
     * @return 文档分类列表
     */
    @GetMapping
    public ResponseEntity<List<DocumentCategory>> getAllDocumentCategories() {
        List<DocumentCategory> categories = documentCategoryService.getAllDocumentCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * 获取所有启用的文档分类
     * @return 文档分类列表
     */
    @GetMapping("/enabled")
    public ResponseEntity<List<DocumentCategory>> getEnabledDocumentCategories() {
        List<DocumentCategory> categories = documentCategoryService.getEnabledDocumentCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * 获取文档分类树
     * @return 文档分类树
     */
    @GetMapping("/tree")
    public ResponseEntity<List<DocumentCategory>> getDocumentCategoryTree() {
        List<DocumentCategory> categories = documentCategoryService.getDocumentCategoryTree();
        return ResponseEntity.ok(categories);
    }

    /**
     * 获取子分类列表
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<DocumentCategory>> getChildDocumentCategories(@PathVariable Long parentId) {
        List<DocumentCategory> categories = documentCategoryService.getChildDocumentCategories(parentId);
        return ResponseEntity.ok(categories);
    }

    /**
     * 创建文档分类
     * @param documentCategory 文档分类信息
     * @return 创建的文档分类
     */
    @PostMapping
    public ResponseEntity<?> createDocumentCategory(@RequestBody DocumentCategory documentCategory) {
        try {
            DocumentCategory createdCategory = documentCategoryService.createDocumentCategory(documentCategory);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新文档分类
     * @param id 文档分类ID
     * @param documentCategory 文档分类信息
     * @return 更新后的文档分类
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDocumentCategory(@PathVariable Long id, @RequestBody DocumentCategory documentCategory) {
        try {
            documentCategory.setId(id);
            DocumentCategory updatedCategory = documentCategoryService.updateDocumentCategory(documentCategory);
            return ResponseEntity.ok(updatedCategory);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除文档分类
     * @param id 文档分类ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDocumentCategory(@PathVariable Long id) {
        try {
            documentCategoryService.deleteDocumentCategory(id);
            return ResponseEntity.ok("文档分类删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 启用/禁用文档分类
     * @param id 文档分类ID
     * @param enabled 是否启用
     * @return 更新后的文档分类
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleDocumentCategoryStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            DocumentCategory category = documentCategoryService.toggleDocumentCategoryStatus(id, enabled);
            return ResponseEntity.ok(category);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

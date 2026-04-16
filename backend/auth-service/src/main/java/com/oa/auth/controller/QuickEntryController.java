package com.oa.auth.controller;

import com.oa.auth.entity.QuickEntry;
import com.oa.auth.service.QuickEntryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 快捷入口控制器
 */
@RestController
@RequestMapping("/quick-entries")
public class QuickEntryController {

    @Autowired
    private QuickEntryService quickEntryService;

    /**
     * 获取所有启用的快捷入口
     * @return 快捷入口列表
     */
    @GetMapping
    public ResponseEntity<List<QuickEntry>> getEnabledQuickEntries() {
        List<QuickEntry> quickEntries = quickEntryService.getEnabledQuickEntries();
        return ResponseEntity.ok(quickEntries);
    }

    /**
     * 创建快捷入口
     * @param quickEntry 快捷入口信息
     * @return 创建的快捷入口
     */
    @PostMapping
    public ResponseEntity<?> createQuickEntry(@RequestBody QuickEntry quickEntry) {
        try {
            QuickEntry createdQuickEntry = quickEntryService.createQuickEntry(quickEntry);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdQuickEntry);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新快捷入口
     * @param id 快捷入口ID
     * @param quickEntry 快捷入口信息
     * @return 更新后的快捷入口
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateQuickEntry(@PathVariable Long id, @RequestBody QuickEntry quickEntry) {
        try {
            quickEntry.setId(id);
            QuickEntry updatedQuickEntry = quickEntryService.updateQuickEntry(quickEntry);
            return ResponseEntity.ok(updatedQuickEntry);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除快捷入口
     * @param id 快捷入口ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuickEntry(@PathVariable Long id) {
        try {
            quickEntryService.deleteQuickEntry(id);
            return ResponseEntity.ok("快捷入口删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 启用/禁用快捷入口
     * @param id 快捷入口ID
     * @param enabled 是否启用
     * @return 更新后的快捷入口
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleQuickEntryStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            QuickEntry quickEntry = quickEntryService.toggleQuickEntryStatus(id, enabled);
            return ResponseEntity.ok(quickEntry);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

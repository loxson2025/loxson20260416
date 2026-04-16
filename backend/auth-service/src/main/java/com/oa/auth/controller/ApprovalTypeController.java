package com.oa.auth.controller;

import com.oa.auth.entity.ApprovalType;
import com.oa.auth.service.ApprovalTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批类型控制器
 */
@RestController
@RequestMapping("/approvals/types")
public class ApprovalTypeController {

    @Autowired
    private ApprovalTypeService approvalTypeService;

    /**
     * 获取所有审批类型
     * @return 审批类型列表
     */
    @GetMapping
    public ResponseEntity<List<ApprovalType>> getAllApprovalTypes() {
        List<ApprovalType> approvalTypes = approvalTypeService.list();
        return ResponseEntity.ok(approvalTypes);
    }

    /**
     * 获取所有启用的审批类型
     * @return 审批类型列表
     */
    @GetMapping("/enabled")
    public ResponseEntity<List<ApprovalType>> getEnabledApprovalTypes() {
        List<ApprovalType> approvalTypes = approvalTypeService.getEnabledApprovalTypes();
        return ResponseEntity.ok(approvalTypes);
    }

    /**
     * 创建审批类型
     * @param approvalType 审批类型信息
     * @return 创建的审批类型
     */
    @PostMapping
    public ResponseEntity<?> createApprovalType(@RequestBody ApprovalType approvalType) {
        try {
            ApprovalType createdApprovalType = approvalTypeService.createApprovalType(approvalType);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalType);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新审批类型
     * @param id 审批类型ID
     * @param approvalType 审批类型信息
     * @return 更新后的审批类型
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateApprovalType(@PathVariable Long id, @RequestBody ApprovalType approvalType) {
        try {
            approvalType.setId(id);
            ApprovalType updatedApprovalType = approvalTypeService.updateApprovalType(approvalType);
            return ResponseEntity.ok(updatedApprovalType);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除审批类型
     * @param id 审批类型ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApprovalType(@PathVariable Long id) {
        try {
            approvalTypeService.deleteApprovalType(id);
            return ResponseEntity.ok("审批类型删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 启用/禁用审批类型
     * @param id 审批类型ID
     * @param enabled 是否启用
     * @return 更新后的审批类型
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleApprovalTypeStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            ApprovalType approvalType = approvalTypeService.toggleApprovalTypeStatus(id, enabled);
            return ResponseEntity.ok(approvalType);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

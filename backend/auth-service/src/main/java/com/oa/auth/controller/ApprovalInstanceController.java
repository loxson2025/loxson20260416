package com.oa.auth.controller;

import com.oa.auth.entity.ApprovalInstance;
import com.oa.auth.service.ApprovalInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批实例控制器
 */
@RestController
@RequestMapping("/approvals/instances")
public class ApprovalInstanceController {

    @Autowired
    private ApprovalInstanceService approvalInstanceService;

    /**
     * 获取所有审批实例
     * @return 审批实例列表
     */
    @GetMapping
    public ResponseEntity<List<ApprovalInstance>> getAllApprovalInstances() {
        List<ApprovalInstance> approvalInstances = approvalInstanceService.list();
        return ResponseEntity.ok(approvalInstances);
    }

    /**
     * 获取用户的审批实例列表
     * @param userId 用户ID
     * @return 审批实例列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApprovalInstance>> getApprovalInstancesByUserId(@PathVariable Long userId) {
        List<ApprovalInstance> approvalInstances = approvalInstanceService.getApprovalInstancesByUserId(userId);
        return ResponseEntity.ok(approvalInstances);
    }

    /**
     * 获取用户的待办审批实例列表
     * @param userId 用户ID
     * @return 待办审批实例列表
     */
    @GetMapping("/user/{userId}/pending")
    public ResponseEntity<List<ApprovalInstance>> getPendingApprovalInstancesByUserId(@PathVariable Long userId) {
        List<ApprovalInstance> approvalInstances = approvalInstanceService.getPendingApprovalInstancesByUserId(userId);
        return ResponseEntity.ok(approvalInstances);
    }

    /**
     * 创建审批实例
     * @param approvalInstance 审批实例信息
     * @return 创建的审批实例
     */
    @PostMapping
    public ResponseEntity<?> createApprovalInstance(@RequestBody ApprovalInstance approvalInstance) {
        try {
            ApprovalInstance createdApprovalInstance = approvalInstanceService.createApprovalInstance(approvalInstance);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalInstance);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新审批实例
     * @param id 审批实例ID
     * @param approvalInstance 审批实例信息
     * @return 更新后的审批实例
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateApprovalInstance(@PathVariable Long id, @RequestBody ApprovalInstance approvalInstance) {
        try {
            approvalInstance.setId(id);
            ApprovalInstance updatedApprovalInstance = approvalInstanceService.updateApprovalInstance(approvalInstance);
            return ResponseEntity.ok(updatedApprovalInstance);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 取消审批实例
     * @param id 审批实例ID
     * @return 取消后的审批实例
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelApprovalInstance(@PathVariable Long id) {
        try {
            ApprovalInstance approvalInstance = approvalInstanceService.cancelApprovalInstance(id);
            return ResponseEntity.ok(approvalInstance);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 完成审批实例
     * @param id 审批实例ID
     * @param status 状态
     * @return 完成后的审批实例
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeApprovalInstance(@PathVariable Long id, @RequestParam String status) {
        try {
            ApprovalInstance approvalInstance = approvalInstanceService.completeApprovalInstance(id, status);
            return ResponseEntity.ok(approvalInstance);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

package com.oa.auth.controller;

import com.oa.auth.entity.ApprovalFlow;
import com.oa.auth.service.ApprovalFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批流程控制器
 */
@RestController
@RequestMapping("/approvals/flows")
public class ApprovalFlowController {

    @Autowired
    private ApprovalFlowService approvalFlowService;

    /**
     * 获取所有审批流程
     * @return 审批流程列表
     */
    @GetMapping
    public ResponseEntity<List<ApprovalFlow>> getAllApprovalFlows() {
        List<ApprovalFlow> approvalFlows = approvalFlowService.list();
        return ResponseEntity.ok(approvalFlows);
    }

    /**
     * 获取所有启用的审批流程
     * @return 审批流程列表
     */
    @GetMapping("/enabled")
    public ResponseEntity<List<ApprovalFlow>> getEnabledApprovalFlows() {
        List<ApprovalFlow> approvalFlows = approvalFlowService.getEnabledApprovalFlows();
        return ResponseEntity.ok(approvalFlows);
    }

    /**
     * 根据审批类型获取审批流程
     * @param approvalTypeId 审批类型ID
     * @return 审批流程列表
     */
    @GetMapping("/type/{approvalTypeId}")
    public ResponseEntity<List<ApprovalFlow>> getApprovalFlowsByTypeId(@PathVariable Long approvalTypeId) {
        List<ApprovalFlow> approvalFlows = approvalFlowService.getApprovalFlowsByTypeId(approvalTypeId);
        return ResponseEntity.ok(approvalFlows);
    }

    /**
     * 创建审批流程
     * @param approvalFlow 审批流程信息
     * @return 创建的审批流程
     */
    @PostMapping
    public ResponseEntity<?> createApprovalFlow(@RequestBody ApprovalFlow approvalFlow) {
        try {
            ApprovalFlow createdApprovalFlow = approvalFlowService.createApprovalFlow(approvalFlow);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalFlow);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新审批流程
     * @param id 审批流程ID
     * @param approvalFlow 审批流程信息
     * @return 更新后的审批流程
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateApprovalFlow(@PathVariable Long id, @RequestBody ApprovalFlow approvalFlow) {
        try {
            approvalFlow.setId(id);
            ApprovalFlow updatedApprovalFlow = approvalFlowService.updateApprovalFlow(approvalFlow);
            return ResponseEntity.ok(updatedApprovalFlow);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除审批流程
     * @param id 审批流程ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApprovalFlow(@PathVariable Long id) {
        try {
            approvalFlowService.deleteApprovalFlow(id);
            return ResponseEntity.ok("审批流程删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 启用/禁用审批流程
     * @param id 审批流程ID
     * @param enabled 是否启用
     * @return 更新后的审批流程
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleApprovalFlowStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            ApprovalFlow approvalFlow = approvalFlowService.toggleApprovalFlowStatus(id, enabled);
            return ResponseEntity.ok(approvalFlow);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

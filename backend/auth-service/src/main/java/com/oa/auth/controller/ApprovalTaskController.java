package com.oa.auth.controller;

import com.oa.auth.entity.ApprovalTask;
import com.oa.auth.service.ApprovalTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 审批任务控制器
 */
@RestController
@RequestMapping("/approvals/tasks")
public class ApprovalTaskController {

    @Autowired
    private ApprovalTaskService approvalTaskService;

    /**
     * 获取所有审批任务
     * @return 审批任务列表
     */
    @GetMapping
    public ResponseEntity<List<ApprovalTask>> getAllApprovalTasks() {
        List<ApprovalTask> approvalTasks = approvalTaskService.list();
        return ResponseEntity.ok(approvalTasks);
    }

    /**
     * 获取用户的审批任务列表
     * @param userId 用户ID
     * @return 审批任务列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ApprovalTask>> getApprovalTasksByUserId(@PathVariable Long userId) {
        List<ApprovalTask> approvalTasks = approvalTaskService.getApprovalTasksByUserId(userId);
        return ResponseEntity.ok(approvalTasks);
    }

    /**
     * 获取用户的待办审批任务列表
     * @param userId 用户ID
     * @return 待办审批任务列表
     */
    @GetMapping("/user/{userId}/pending")
    public ResponseEntity<List<ApprovalTask>> getPendingApprovalTasksByUserId(@PathVariable Long userId) {
        List<ApprovalTask> approvalTasks = approvalTaskService.getPendingApprovalTasksByUserId(userId);
        return ResponseEntity.ok(approvalTasks);
    }

    /**
     * 根据实例ID获取审批任务列表
     * @param instanceId 实例ID
     * @return 审批任务列表
     */
    @GetMapping("/instance/{instanceId}")
    public ResponseEntity<List<ApprovalTask>> getApprovalTasksByInstanceId(@PathVariable Long instanceId) {
        List<ApprovalTask> approvalTasks = approvalTaskService.getApprovalTasksByInstanceId(instanceId);
        return ResponseEntity.ok(approvalTasks);
    }

    /**
     * 创建审批任务
     * @param approvalTask 审批任务信息
     * @return 创建的审批任务
     */
    @PostMapping
    public ResponseEntity<?> createApprovalTask(@RequestBody ApprovalTask approvalTask) {
        try {
            ApprovalTask createdApprovalTask = approvalTaskService.createApprovalTask(approvalTask);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalTask);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 批量创建审批任务
     * @param approvalTasks 审批任务列表
     * @return 创建的审批任务列表
     */
    @PostMapping("/batch")
    public ResponseEntity<?> batchCreateApprovalTasks(@RequestBody List<ApprovalTask> approvalTasks) {
        try {
            List<ApprovalTask> createdApprovalTasks = approvalTaskService.batchCreateApprovalTasks(approvalTasks);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApprovalTasks);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 审批任务
     * @param id 审批任务ID
     * @param status 状态
     * @param comment 审批意见
     * @return 审批后的审批任务
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveTask(@PathVariable Long id, @RequestParam String status, @RequestParam String comment) {
        try {
            ApprovalTask approvalTask = approvalTaskService.approveTask(id, status, comment);
            return ResponseEntity.ok(approvalTask);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除审批任务
     * @param id 审批任务ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApprovalTask(@PathVariable Long id) {
        try {
            approvalTaskService.deleteApprovalTask(id);
            return ResponseEntity.ok("审批任务删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

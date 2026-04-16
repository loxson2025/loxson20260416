package com.oa.auth.controller;

import com.oa.auth.entity.LeaveApplication;
import com.oa.auth.service.LeaveApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 请假申请控制器
 */
@RestController
@RequestMapping("/attendance/leave-applications")
public class LeaveApplicationController {

    @Autowired
    private LeaveApplicationService leaveApplicationService;

    /**
     * 获取所有请假申请
     * @return 请假申请列表
     */
    @GetMapping
    public ResponseEntity<List<LeaveApplication>> getAllLeaveApplications() {
        List<LeaveApplication> applications = leaveApplicationService.list();
        return ResponseEntity.ok(applications);
    }

    /**
     * 获取用户的请假申请列表
     * @param userId 用户ID
     * @return 请假申请列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<LeaveApplication>> getLeaveApplicationsByUserId(@PathVariable Long userId) {
        List<LeaveApplication> applications = leaveApplicationService.getLeaveApplicationsByUserId(userId);
        return ResponseEntity.ok(applications);
    }

    /**
     * 获取用户指定状态的请假申请列表
     * @param userId 用户ID
     * @param status 状态
     * @return 请假申请列表
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<LeaveApplication>> getLeaveApplicationsByUserIdAndStatus(@PathVariable Long userId, @PathVariable String status) {
        List<LeaveApplication> applications = leaveApplicationService.getLeaveApplicationsByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(applications);
    }

    /**
     * 创建请假申请
     * @param leaveApplication 请假申请信息
     * @return 创建的请假申请
     */
    @PostMapping
    public ResponseEntity<?> createLeaveApplication(@RequestBody LeaveApplication leaveApplication) {
        try {
            LeaveApplication createdApplication = leaveApplicationService.createLeaveApplication(leaveApplication);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApplication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新请假申请
     * @param id 请假申请ID
     * @param leaveApplication 请假申请信息
     * @return 更新后的请假申请
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateLeaveApplication(@PathVariable Long id, @RequestBody LeaveApplication leaveApplication) {
        try {
            leaveApplication.setId(id);
            LeaveApplication updatedApplication = leaveApplicationService.updateLeaveApplication(leaveApplication);
            return ResponseEntity.ok(updatedApplication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除请假申请
     * @param id 请假申请ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLeaveApplication(@PathVariable Long id) {
        try {
            leaveApplicationService.deleteLeaveApplication(id);
            return ResponseEntity.ok("请假申请删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 审批请假申请
     * @param id 请假申请ID
     * @param status 状态
     * @param approvalInstanceId 审批实例ID
     * @return 审批后的请假申请
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveLeaveApplication(@PathVariable Long id, @RequestParam String status, @RequestParam Long approvalInstanceId) {
        try {
            LeaveApplication application = leaveApplicationService.approveLeaveApplication(id, status, approvalInstanceId);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

package com.oa.auth.controller;

import com.oa.auth.entity.OvertimeApplication;
import com.oa.auth.service.OvertimeApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 加班申请控制器
 */
@RestController
@RequestMapping("/attendance/overtime-applications")
public class OvertimeApplicationController {

    @Autowired
    private OvertimeApplicationService overtimeApplicationService;

    /**
     * 获取所有加班申请
     * @return 加班申请列表
     */
    @GetMapping
    public ResponseEntity<List<OvertimeApplication>> getAllOvertimeApplications() {
        List<OvertimeApplication> applications = overtimeApplicationService.list();
        return ResponseEntity.ok(applications);
    }

    /**
     * 获取用户的加班申请列表
     * @param userId 用户ID
     * @return 加班申请列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OvertimeApplication>> getOvertimeApplicationsByUserId(@PathVariable Long userId) {
        List<OvertimeApplication> applications = overtimeApplicationService.getOvertimeApplicationsByUserId(userId);
        return ResponseEntity.ok(applications);
    }

    /**
     * 获取用户指定状态的加班申请列表
     * @param userId 用户ID
     * @param status 状态
     * @return 加班申请列表
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<OvertimeApplication>> getOvertimeApplicationsByUserIdAndStatus(@PathVariable Long userId, @PathVariable String status) {
        List<OvertimeApplication> applications = overtimeApplicationService.getOvertimeApplicationsByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(applications);
    }

    /**
     * 创建加班申请
     * @param overtimeApplication 加班申请信息
     * @return 创建的加班申请
     */
    @PostMapping
    public ResponseEntity<?> createOvertimeApplication(@RequestBody OvertimeApplication overtimeApplication) {
        try {
            OvertimeApplication createdApplication = overtimeApplicationService.createOvertimeApplication(overtimeApplication);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdApplication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新加班申请
     * @param id 加班申请ID
     * @param overtimeApplication 加班申请信息
     * @return 更新后的加班申请
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOvertimeApplication(@PathVariable Long id, @RequestBody OvertimeApplication overtimeApplication) {
        try {
            overtimeApplication.setId(id);
            OvertimeApplication updatedApplication = overtimeApplicationService.updateOvertimeApplication(overtimeApplication);
            return ResponseEntity.ok(updatedApplication);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除加班申请
     * @param id 加班申请ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOvertimeApplication(@PathVariable Long id) {
        try {
            overtimeApplicationService.deleteOvertimeApplication(id);
            return ResponseEntity.ok("加班申请删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 审批加班申请
     * @param id 加班申请ID
     * @param status 状态
     * @param approvalInstanceId 审批实例ID
     * @return 审批后的加班申请
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveOvertimeApplication(@PathVariable Long id, @RequestParam String status, @RequestParam Long approvalInstanceId) {
        try {
            OvertimeApplication application = overtimeApplicationService.approveOvertimeApplication(id, status, approvalInstanceId);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

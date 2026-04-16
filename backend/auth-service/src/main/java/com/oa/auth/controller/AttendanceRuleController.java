package com.oa.auth.controller;

import com.oa.auth.entity.AttendanceRule;
import com.oa.auth.service.AttendanceRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 考勤规则控制器
 */
@RestController
@RequestMapping("/attendance/rules")
public class AttendanceRuleController {

    @Autowired
    private AttendanceRuleService attendanceRuleService;

    /**
     * 获取所有考勤规则
     * @return 考勤规则列表
     */
    @GetMapping
    public ResponseEntity<List<AttendanceRule>> getAllAttendanceRules() {
        List<AttendanceRule> rules = attendanceRuleService.getAllAttendanceRules();
        return ResponseEntity.ok(rules);
    }

    /**
     * 获取启用的考勤规则
     * @return 考勤规则
     */
    @GetMapping("/enabled")
    public ResponseEntity<AttendanceRule> getEnabledAttendanceRule() {
        AttendanceRule rule = attendanceRuleService.getEnabledAttendanceRule();
        return ResponseEntity.ok(rule);
    }

    /**
     * 创建考勤规则
     * @param attendanceRule 考勤规则信息
     * @return 创建的考勤规则
     */
    @PostMapping
    public ResponseEntity<?> createAttendanceRule(@RequestBody AttendanceRule attendanceRule) {
        try {
            AttendanceRule createdRule = attendanceRuleService.createAttendanceRule(attendanceRule);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRule);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新考勤规则
     * @param id 考勤规则ID
     * @param attendanceRule 考勤规则信息
     * @return 更新后的考勤规则
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAttendanceRule(@PathVariable Long id, @RequestBody AttendanceRule attendanceRule) {
        try {
            attendanceRule.setId(id);
            AttendanceRule updatedRule = attendanceRuleService.updateAttendanceRule(attendanceRule);
            return ResponseEntity.ok(updatedRule);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除考勤规则
     * @param id 考勤规则ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAttendanceRule(@PathVariable Long id) {
        try {
            attendanceRuleService.deleteAttendanceRule(id);
            return ResponseEntity.ok("考勤规则删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 启用/禁用考勤规则
     * @param id 考勤规则ID
     * @param enabled 是否启用
     * @return 更新后的考勤规则
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleAttendanceRuleStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        try {
            AttendanceRule rule = attendanceRuleService.toggleAttendanceRuleStatus(id, enabled);
            return ResponseEntity.ok(rule);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.AttendanceRule;

import java.util.List;

/**
 * 考勤规则服务接口
 */
public interface AttendanceRuleService extends IService<AttendanceRule> {

    /**
     * 获取所有考勤规则
     * @return 考勤规则列表
     */
    List<AttendanceRule> getAllAttendanceRules();

    /**
     * 获取启用的考勤规则
     * @return 考勤规则
     */
    AttendanceRule getEnabledAttendanceRule();

    /**
     * 创建考勤规则
     * @param attendanceRule 考勤规则信息
     * @return 创建的考勤规则
     */
    AttendanceRule createAttendanceRule(AttendanceRule attendanceRule);

    /**
     * 更新考勤规则
     * @param attendanceRule 考勤规则信息
     * @return 更新后的考勤规则
     */
    AttendanceRule updateAttendanceRule(AttendanceRule attendanceRule);

    /**
     * 删除考勤规则
     * @param id 考勤规则ID
     */
    void deleteAttendanceRule(Long id);

    /**
     * 启用/禁用考勤规则
     * @param id 考勤规则ID
     * @param enabled 是否启用
     * @return 更新后的考勤规则
     */
    AttendanceRule toggleAttendanceRuleStatus(Long id, Boolean enabled);
}

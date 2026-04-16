package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.LeaveApplication;

import java.time.LocalDate;
import java.util.List;

/**
 * 请假申请服务接口
 */
public interface LeaveApplicationService extends IService<LeaveApplication> {

    /**
     * 获取用户的请假申请列表
     * @param userId 用户ID
     * @return 请假申请列表
     */
    List<LeaveApplication> getLeaveApplicationsByUserId(Long userId);

    /**
     * 获取用户指定状态的请假申请列表
     * @param userId 用户ID
     * @param status 状态
     * @return 请假申请列表
     */
    List<LeaveApplication> getLeaveApplicationsByUserIdAndStatus(Long userId, String status);

    /**
     * 创建请假申请
     * @param leaveApplication 请假申请信息
     * @return 创建的请假申请
     */
    LeaveApplication createLeaveApplication(LeaveApplication leaveApplication);

    /**
     * 更新请假申请
     * @param leaveApplication 请假申请信息
     * @return 更新后的请假申请
     */
    LeaveApplication updateLeaveApplication(LeaveApplication leaveApplication);

    /**
     * 删除请假申请
     * @param id 请假申请ID
     */
    void deleteLeaveApplication(Long id);

    /**
     * 审批请假申请
     * @param id 请假申请ID
     * @param status 状态
     * @param approvalInstanceId 审批实例ID
     * @return 审批后的请假申请
     */
    LeaveApplication approveLeaveApplication(Long id, String status, Long approvalInstanceId);

    /**
     * 获取用户在指定日期范围内的请假天数
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 请假天数
     */
    int getLeaveDaysByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate);
}

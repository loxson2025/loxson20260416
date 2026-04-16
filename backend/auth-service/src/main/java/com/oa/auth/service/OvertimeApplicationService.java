package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.OvertimeApplication;

import java.time.LocalDate;
import java.util.List;

/**
 * 加班申请服务接口
 */
public interface OvertimeApplicationService extends IService<OvertimeApplication> {

    /**
     * 获取用户的加班申请列表
     * @param userId 用户ID
     * @return 加班申请列表
     */
    List<OvertimeApplication> getOvertimeApplicationsByUserId(Long userId);

    /**
     * 获取用户指定状态的加班申请列表
     * @param userId 用户ID
     * @param status 状态
     * @return 加班申请列表
     */
    List<OvertimeApplication> getOvertimeApplicationsByUserIdAndStatus(Long userId, String status);

    /**
     * 创建加班申请
     * @param overtimeApplication 加班申请信息
     * @return 创建的加班申请
     */
    OvertimeApplication createOvertimeApplication(OvertimeApplication overtimeApplication);

    /**
     * 更新加班申请
     * @param overtimeApplication 加班申请信息
     * @return 更新后的加班申请
     */
    OvertimeApplication updateOvertimeApplication(OvertimeApplication overtimeApplication);

    /**
     * 删除加班申请
     * @param id 加班申请ID
     */
    void deleteOvertimeApplication(Long id);

    /**
     * 审批加班申请
     * @param id 加班申请ID
     * @param status 状态
     * @param approvalInstanceId 审批实例ID
     * @return 审批后的加班申请
     */
    OvertimeApplication approveOvertimeApplication(Long id, String status, Long approvalInstanceId);

    /**
     * 获取用户在指定日期范围内的加班时长
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 加班时长
     */
    double getOvertimeHoursByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate);
}

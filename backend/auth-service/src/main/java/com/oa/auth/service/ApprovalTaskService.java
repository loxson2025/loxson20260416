package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.ApprovalTask;

import java.util.List;

/**
 * 审批任务服务接口
 */
public interface ApprovalTaskService extends IService<ApprovalTask> {

    /**
     * 获取用户的审批任务列表
     * @param userId 用户ID
     * @return 审批任务列表
     */
    List<ApprovalTask> getApprovalTasksByUserId(Long userId);

    /**
     * 获取用户的待办审批任务列表
     * @param userId 用户ID
     * @return 待办审批任务列表
     */
    List<ApprovalTask> getPendingApprovalTasksByUserId(Long userId);

    /**
     * 根据实例ID获取审批任务列表
     * @param instanceId 实例ID
     * @return 审批任务列表
     */
    List<ApprovalTask> getApprovalTasksByInstanceId(Long instanceId);

    /**
     * 创建审批任务
     * @param approvalTask 审批任务信息
     * @return 创建的审批任务
     */
    ApprovalTask createApprovalTask(ApprovalTask approvalTask);

    /**
     * 批量创建审批任务
     * @param approvalTasks 审批任务列表
     * @return 创建的审批任务列表
     */
    List<ApprovalTask> batchCreateApprovalTasks(List<ApprovalTask> approvalTasks);

    /**
     * 审批任务
     * @param id 审批任务ID
     * @param status 状态
     * @param comment 审批意见
     * @return 审批后的审批任务
     */
    ApprovalTask approveTask(Long id, String status, String comment);

    /**
     * 删除审批任务
     * @param id 审批任务ID
     */
    void deleteApprovalTask(Long id);
}

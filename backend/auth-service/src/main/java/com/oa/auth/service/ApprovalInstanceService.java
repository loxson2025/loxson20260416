package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.ApprovalInstance;

import java.util.List;

/**
 * 审批实例服务接口
 */
public interface ApprovalInstanceService extends IService<ApprovalInstance> {

    /**
     * 获取用户的审批实例列表
     * @param userId 用户ID
     * @return 审批实例列表
     */
    List<ApprovalInstance> getApprovalInstancesByUserId(Long userId);

    /**
     * 获取用户的待办审批实例列表
     * @param userId 用户ID
     * @return 待办审批实例列表
     */
    List<ApprovalInstance> getPendingApprovalInstancesByUserId(Long userId);

    /**
     * 创建审批实例
     * @param approvalInstance 审批实例信息
     * @return 创建的审批实例
     */
    ApprovalInstance createApprovalInstance(ApprovalInstance approvalInstance);

    /**
     * 更新审批实例
     * @param approvalInstance 审批实例信息
     * @return 更新后的审批实例
     */
    ApprovalInstance updateApprovalInstance(ApprovalInstance approvalInstance);

    /**
     * 取消审批实例
     * @param id 审批实例ID
     * @return 取消后的审批实例
     */
    ApprovalInstance cancelApprovalInstance(Long id);

    /**
     * 完成审批实例
     * @param id 审批实例ID
     * @param status 状态
     * @return 完成后的审批实例
     */
    ApprovalInstance completeApprovalInstance(Long id, String status);
}

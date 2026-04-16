package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.ApprovalFlow;

import java.util.List;

/**
 * 审批流程服务接口
 */
public interface ApprovalFlowService extends IService<ApprovalFlow> {

    /**
     * 获取所有启用的审批流程
     * @return 审批流程列表
     */
    List<ApprovalFlow> getEnabledApprovalFlows();

    /**
     * 根据审批类型获取审批流程
     * @param approvalTypeId 审批类型ID
     * @return 审批流程列表
     */
    List<ApprovalFlow> getApprovalFlowsByTypeId(Long approvalTypeId);

    /**
     * 创建审批流程
     * @param approvalFlow 审批流程信息
     * @return 创建的审批流程
     */
    ApprovalFlow createApprovalFlow(ApprovalFlow approvalFlow);

    /**
     * 更新审批流程
     * @param approvalFlow 审批流程信息
     * @return 更新后的审批流程
     */
    ApprovalFlow updateApprovalFlow(ApprovalFlow approvalFlow);

    /**
     * 删除审批流程
     * @param id 审批流程ID
     */
    void deleteApprovalFlow(Long id);

    /**
     * 启用/禁用审批流程
     * @param id 审批流程ID
     * @param enabled 是否启用
     * @return 更新后的审批流程
     */
    ApprovalFlow toggleApprovalFlowStatus(Long id, Boolean enabled);
}

package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.ApprovalNode;

import java.util.List;

/**
 * 审批节点服务接口
 */
public interface ApprovalNodeService extends IService<ApprovalNode> {

    /**
     * 根据流程ID获取审批节点列表
     * @param flowId 流程ID
     * @return 审批节点列表
     */
    List<ApprovalNode> getApprovalNodesByFlowId(Long flowId);

    /**
     * 创建审批节点
     * @param approvalNode 审批节点信息
     * @return 创建的审批节点
     */
    ApprovalNode createApprovalNode(ApprovalNode approvalNode);

    /**
     * 更新审批节点
     * @param approvalNode 审批节点信息
     * @return 更新后的审批节点
     */
    ApprovalNode updateApprovalNode(ApprovalNode approvalNode);

    /**
     * 删除审批节点
     * @param id 审批节点ID
     */
    void deleteApprovalNode(Long id);

    /**
     * 批量创建审批节点
     * @param approvalNodes 审批节点列表
     * @return 创建的审批节点列表
     */
    List<ApprovalNode> batchCreateApprovalNodes(List<ApprovalNode> approvalNodes);

    /**
     * 批量删除审批节点
     * @param flowId 流程ID
     */
    void deleteApprovalNodesByFlowId(Long flowId);
}

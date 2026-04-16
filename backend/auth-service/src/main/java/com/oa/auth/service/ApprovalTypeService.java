package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.ApprovalType;

import java.util.List;

/**
 * 审批类型服务接口
 */
public interface ApprovalTypeService extends IService<ApprovalType> {

    /**
     * 获取所有启用的审批类型
     * @return 审批类型列表
     */
    List<ApprovalType> getEnabledApprovalTypes();

    /**
     * 创建审批类型
     * @param approvalType 审批类型信息
     * @return 创建的审批类型
     */
    ApprovalType createApprovalType(ApprovalType approvalType);

    /**
     * 更新审批类型
     * @param approvalType 审批类型信息
     * @return 更新后的审批类型
     */
    ApprovalType updateApprovalType(ApprovalType approvalType);

    /**
     * 删除审批类型
     * @param id 审批类型ID
     */
    void deleteApprovalType(Long id);

    /**
     * 启用/禁用审批类型
     * @param id 审批类型ID
     * @param enabled 是否启用
     * @return 更新后的审批类型
     */
    ApprovalType toggleApprovalTypeStatus(Long id, Boolean enabled);
}

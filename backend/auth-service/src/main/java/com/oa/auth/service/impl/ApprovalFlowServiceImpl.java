package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.ApprovalFlow;
import com.oa.auth.repository.ApprovalFlowMapper;
import com.oa.auth.service.ApprovalFlowService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批流程服务实现
 */
@Service
public class ApprovalFlowServiceImpl extends ServiceImpl<ApprovalFlowMapper, ApprovalFlow> implements ApprovalFlowService {

    @Override
    public List<ApprovalFlow> getEnabledApprovalFlows() {
        LambdaQueryWrapper<ApprovalFlow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalFlow::getIsEnabled, true);
        queryWrapper.orderByAsc(ApprovalFlow::getId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<ApprovalFlow> getApprovalFlowsByTypeId(Long approvalTypeId) {
        LambdaQueryWrapper<ApprovalFlow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalFlow::getApprovalTypeId, approvalTypeId);
        queryWrapper.eq(ApprovalFlow::getIsEnabled, true);
        queryWrapper.orderByAsc(ApprovalFlow::getId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public ApprovalFlow createApprovalFlow(ApprovalFlow approvalFlow) {
        // 设置默认值
        if (approvalFlow.getIsEnabled() == null) {
            approvalFlow.setIsEnabled(true);
        }
        approvalFlow.setCreateTime(LocalDateTime.now());
        approvalFlow.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(approvalFlow);
        return approvalFlow;
    }

    @Override
    public ApprovalFlow updateApprovalFlow(ApprovalFlow approvalFlow) {
        approvalFlow.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(approvalFlow);
        return approvalFlow;
    }

    @Override
    public void deleteApprovalFlow(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public ApprovalFlow toggleApprovalFlowStatus(Long id, Boolean enabled) {
        ApprovalFlow approvalFlow = baseMapper.selectById(id);
        if (approvalFlow != null) {
            approvalFlow.setIsEnabled(enabled);
            approvalFlow.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(approvalFlow);
        }
        return approvalFlow;
    }
}

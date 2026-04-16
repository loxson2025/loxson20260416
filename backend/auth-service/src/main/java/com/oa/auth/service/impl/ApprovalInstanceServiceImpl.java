package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.ApprovalInstance;
import com.oa.auth.repository.ApprovalInstanceMapper;
import com.oa.auth.service.ApprovalInstanceService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批实例服务实现
 */
@Service
public class ApprovalInstanceServiceImpl extends ServiceImpl<ApprovalInstanceMapper, ApprovalInstance> implements ApprovalInstanceService {

    @Override
    public List<ApprovalInstance> getApprovalInstancesByUserId(Long userId) {
        LambdaQueryWrapper<ApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalInstance::getApplicantId, userId);
        queryWrapper.orderByDesc(ApprovalInstance::getSubmitTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<ApprovalInstance> getPendingApprovalInstancesByUserId(Long userId) {
        // 这里需要关联查询审批任务表，获取用户作为审批人的待办审批实例
        // 由于简化实现，暂时只返回用户作为申请人的待办审批实例
        LambdaQueryWrapper<ApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalInstance::getApplicantId, userId);
        queryWrapper.eq(ApprovalInstance::getStatus, "PENDING");
        queryWrapper.orderByDesc(ApprovalInstance::getSubmitTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public ApprovalInstance createApprovalInstance(ApprovalInstance approvalInstance) {
        // 设置默认值
        if (approvalInstance.getStatus() == null) {
            approvalInstance.setStatus("PENDING");
        }
        if (approvalInstance.getSubmitTime() == null) {
            approvalInstance.setSubmitTime(LocalDateTime.now());
        }
        approvalInstance.setCreateTime(LocalDateTime.now());
        approvalInstance.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(approvalInstance);
        return approvalInstance;
    }

    @Override
    public ApprovalInstance updateApprovalInstance(ApprovalInstance approvalInstance) {
        approvalInstance.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(approvalInstance);
        return approvalInstance;
    }

    @Override
    public ApprovalInstance cancelApprovalInstance(Long id) {
        ApprovalInstance approvalInstance = baseMapper.selectById(id);
        if (approvalInstance != null) {
            approvalInstance.setStatus("CANCELLED");
            approvalInstance.setCompleteTime(LocalDateTime.now());
            approvalInstance.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(approvalInstance);
        }
        return approvalInstance;
    }

    @Override
    public ApprovalInstance completeApprovalInstance(Long id, String status) {
        ApprovalInstance approvalInstance = baseMapper.selectById(id);
        if (approvalInstance != null) {
            approvalInstance.setStatus(status);
            approvalInstance.setCompleteTime(LocalDateTime.now());
            approvalInstance.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(approvalInstance);
        }
        return approvalInstance;
    }
}

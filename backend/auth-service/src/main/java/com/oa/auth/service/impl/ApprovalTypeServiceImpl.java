package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.ApprovalType;
import com.oa.auth.repository.ApprovalTypeMapper;
import com.oa.auth.service.ApprovalTypeService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批类型服务实现
 */
@Service
public class ApprovalTypeServiceImpl extends ServiceImpl<ApprovalTypeMapper, ApprovalType> implements ApprovalTypeService {

    @Override
    public List<ApprovalType> getEnabledApprovalTypes() {
        LambdaQueryWrapper<ApprovalType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalType::getIsEnabled, true);
        queryWrapper.orderByAsc(ApprovalType::getId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public ApprovalType createApprovalType(ApprovalType approvalType) {
        // 设置默认值
        if (approvalType.getIsEnabled() == null) {
            approvalType.setIsEnabled(true);
        }
        approvalType.setCreateTime(LocalDateTime.now());
        approvalType.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(approvalType);
        return approvalType;
    }

    @Override
    public ApprovalType updateApprovalType(ApprovalType approvalType) {
        approvalType.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(approvalType);
        return approvalType;
    }

    @Override
    public void deleteApprovalType(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public ApprovalType toggleApprovalTypeStatus(Long id, Boolean enabled) {
        ApprovalType approvalType = baseMapper.selectById(id);
        if (approvalType != null) {
            approvalType.setIsEnabled(enabled);
            approvalType.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(approvalType);
        }
        return approvalType;
    }
}

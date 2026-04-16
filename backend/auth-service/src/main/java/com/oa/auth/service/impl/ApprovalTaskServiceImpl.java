package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.ApprovalTask;
import com.oa.auth.repository.ApprovalTaskMapper;
import com.oa.auth.service.ApprovalTaskService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审批任务服务实现
 */
@Service
public class ApprovalTaskServiceImpl extends ServiceImpl<ApprovalTaskMapper, ApprovalTask> implements ApprovalTaskService {

    @Override
    public List<ApprovalTask> getApprovalTasksByUserId(Long userId) {
        LambdaQueryWrapper<ApprovalTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalTask::getAssigneeId, userId);
        queryWrapper.orderByDesc(ApprovalTask::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<ApprovalTask> getPendingApprovalTasksByUserId(Long userId) {
        LambdaQueryWrapper<ApprovalTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalTask::getAssigneeId, userId);
        queryWrapper.eq(ApprovalTask::getStatus, "PENDING");
        queryWrapper.orderByDesc(ApprovalTask::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<ApprovalTask> getApprovalTasksByInstanceId(Long instanceId) {
        LambdaQueryWrapper<ApprovalTask> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApprovalTask::getInstanceId, instanceId);
        queryWrapper.orderByAsc(ApprovalTask::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public ApprovalTask createApprovalTask(ApprovalTask approvalTask) {
        // 设置默认值
        if (approvalTask.getStatus() == null) {
            approvalTask.setStatus("PENDING");
        }
        approvalTask.setCreateTime(LocalDateTime.now());
        approvalTask.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(approvalTask);
        return approvalTask;
    }

    @Override
    public List<ApprovalTask> batchCreateApprovalTasks(List<ApprovalTask> approvalTasks) {
        for (ApprovalTask task : approvalTasks) {
            if (task.getStatus() == null) {
                task.setStatus("PENDING");
            }
            task.setCreateTime(LocalDateTime.now());
            task.setUpdateTime(LocalDateTime.now());
        }
        saveBatch(approvalTasks);
        return approvalTasks;
    }

    @Override
    public ApprovalTask approveTask(Long id, String status, String comment) {
        ApprovalTask approvalTask = baseMapper.selectById(id);
        if (approvalTask != null) {
            approvalTask.setStatus(status);
            approvalTask.setComment(comment);
            approvalTask.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(approvalTask);
        }
        return approvalTask;
    }

    @Override
    public void deleteApprovalTask(Long id) {
        baseMapper.deleteById(id);
    }
}

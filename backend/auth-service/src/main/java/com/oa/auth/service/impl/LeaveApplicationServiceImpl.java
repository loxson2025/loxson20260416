package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.LeaveApplication;
import com.oa.auth.repository.LeaveApplicationMapper;
import com.oa.auth.service.LeaveApplicationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 请假申请服务实现
 */
@Service
public class LeaveApplicationServiceImpl extends ServiceImpl<LeaveApplicationMapper, LeaveApplication> implements LeaveApplicationService {

    @Override
    public List<LeaveApplication> getLeaveApplicationsByUserId(Long userId) {
        LambdaQueryWrapper<LeaveApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LeaveApplication::getUserId, userId);
        queryWrapper.orderByDesc(LeaveApplication::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<LeaveApplication> getLeaveApplicationsByUserIdAndStatus(Long userId, String status) {
        LambdaQueryWrapper<LeaveApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LeaveApplication::getUserId, userId);
        queryWrapper.eq(LeaveApplication::getStatus, status);
        queryWrapper.orderByDesc(LeaveApplication::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public LeaveApplication createLeaveApplication(LeaveApplication leaveApplication) {
        // 设置默认值
        if (leaveApplication.getStatus() == null) {
            leaveApplication.setStatus("PENDING");
        }
        leaveApplication.setCreateTime(LocalDateTime.now());
        leaveApplication.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(leaveApplication);
        return leaveApplication;
    }

    @Override
    public LeaveApplication updateLeaveApplication(LeaveApplication leaveApplication) {
        leaveApplication.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(leaveApplication);
        return leaveApplication;
    }

    @Override
    public void deleteLeaveApplication(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public LeaveApplication approveLeaveApplication(Long id, String status, Long approvalInstanceId) {
        LeaveApplication leaveApplication = baseMapper.selectById(id);
        if (leaveApplication != null) {
            leaveApplication.setStatus(status);
            leaveApplication.setApprovalInstanceId(approvalInstanceId);
            leaveApplication.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(leaveApplication);
        }
        return leaveApplication;
    }

    @Override
    public int getLeaveDaysByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<LeaveApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LeaveApplication::getUserId, userId);
        queryWrapper.eq(LeaveApplication::getStatus, "APPROVED");
        queryWrapper.and(wrapper -> wrapper
                .between(LeaveApplication::getStartDate, startDate, endDate)
                .or()
                .between(LeaveApplication::getEndDate, startDate, endDate)
                .or()
                .and(w -> w.le(LeaveApplication::getStartDate, startDate).ge(LeaveApplication::getEndDate, endDate))
        );
        List<LeaveApplication> leaveApplications = baseMapper.selectList(queryWrapper);

        int totalDays = 0;
        for (LeaveApplication application : leaveApplications) {
            LocalDate appStartDate = application.getStartDate();
            LocalDate appEndDate = application.getEndDate();

            // 计算与查询范围的交集
            LocalDate intersectStart = appStartDate.isAfter(startDate) ? appStartDate : startDate;
            LocalDate intersectEnd = appEndDate.isBefore(endDate) ? appEndDate : endDate;

            if (!intersectStart.isAfter(intersectEnd)) {
                long days = ChronoUnit.DAYS.between(intersectStart, intersectEnd) + 1;
                totalDays += days;
            }
        }
        return totalDays;
    }
}

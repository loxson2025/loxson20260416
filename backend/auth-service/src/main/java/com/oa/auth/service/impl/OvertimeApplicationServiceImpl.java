package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.OvertimeApplication;
import com.oa.auth.repository.OvertimeApplicationMapper;
import com.oa.auth.service.OvertimeApplicationService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 加班申请服务实现
 */
@Service
public class OvertimeApplicationServiceImpl extends ServiceImpl<OvertimeApplicationMapper, OvertimeApplication> implements OvertimeApplicationService {

    @Override
    public List<OvertimeApplication> getOvertimeApplicationsByUserId(Long userId) {
        LambdaQueryWrapper<OvertimeApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OvertimeApplication::getUserId, userId);
        queryWrapper.orderByDesc(OvertimeApplication::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<OvertimeApplication> getOvertimeApplicationsByUserIdAndStatus(Long userId, String status) {
        LambdaQueryWrapper<OvertimeApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OvertimeApplication::getUserId, userId);
        queryWrapper.eq(OvertimeApplication::getStatus, status);
        queryWrapper.orderByDesc(OvertimeApplication::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public OvertimeApplication createOvertimeApplication(OvertimeApplication overtimeApplication) {
        // 设置默认值
        if (overtimeApplication.getStatus() == null) {
            overtimeApplication.setStatus("PENDING");
        }
        overtimeApplication.setCreateTime(LocalDateTime.now());
        overtimeApplication.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(overtimeApplication);
        return overtimeApplication;
    }

    @Override
    public OvertimeApplication updateOvertimeApplication(OvertimeApplication overtimeApplication) {
        overtimeApplication.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(overtimeApplication);
        return overtimeApplication;
    }

    @Override
    public void deleteOvertimeApplication(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public OvertimeApplication approveOvertimeApplication(Long id, String status, Long approvalInstanceId) {
        OvertimeApplication overtimeApplication = baseMapper.selectById(id);
        if (overtimeApplication != null) {
            overtimeApplication.setStatus(status);
            overtimeApplication.setApprovalInstanceId(approvalInstanceId);
            overtimeApplication.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(overtimeApplication);
        }
        return overtimeApplication;
    }

    @Override
    public double getOvertimeHoursByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<OvertimeApplication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OvertimeApplication::getUserId, userId);
        queryWrapper.eq(OvertimeApplication::getStatus, "APPROVED");
        queryWrapper.between(OvertimeApplication::getDate, startDate, endDate);
        List<OvertimeApplication> overtimeApplications = baseMapper.selectList(queryWrapper);

        double totalHours = 0;
        for (OvertimeApplication application : overtimeApplications) {
            totalHours += application.getHours().doubleValue();
        }
        return totalHours;
    }
}

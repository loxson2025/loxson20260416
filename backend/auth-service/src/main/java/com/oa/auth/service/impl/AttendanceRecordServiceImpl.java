package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.AttendanceRecord;
import com.oa.auth.entity.AttendanceRule;
import com.oa.auth.repository.AttendanceRecordMapper;
import com.oa.auth.repository.AttendanceRuleMapper;
import com.oa.auth.service.AttendanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * 考勤记录服务实现
 */
@Service
public class AttendanceRecordServiceImpl extends ServiceImpl<AttendanceRecordMapper, AttendanceRecord> implements AttendanceRecordService {

    @Autowired
    private AttendanceRuleMapper attendanceRuleMapper;

    @Override
    public List<AttendanceRecord> getAttendanceRecordsByUserId(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<AttendanceRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AttendanceRecord::getUserId, userId);
        queryWrapper.between(AttendanceRecord::getDate, startDate, endDate);
        queryWrapper.orderByDesc(AttendanceRecord::getDate);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public AttendanceRecord getAttendanceRecordByUserIdAndDate(Long userId, LocalDate date) {
        LambdaQueryWrapper<AttendanceRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AttendanceRecord::getUserId, userId);
        queryWrapper.eq(AttendanceRecord::getDate, date);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public AttendanceRecord checkIn(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime nowTime = now.toLocalTime();

        // 获取当前考勤规则
        AttendanceRule rule = getCurrentAttendanceRule();

        // 检查是否已经打卡
        AttendanceRecord record = getAttendanceRecordByUserIdAndDate(userId, today);
        if (record == null) {
            record = new AttendanceRecord();
            record.setUserId(userId);
            record.setDate(today);
            record.setCreateTime(now);
        }

        // 设置打卡时间
        record.setCheckInTime(now);

        // 计算状态
        String status = "NORMAL";
        if (rule != null && nowTime.isAfter(rule.getLateThreshold())) {
            status = "LATE";
        }
        record.setStatus(status);

        record.setUpdateTime(now);
        saveOrUpdate(record);
        return record;
    }

    @Override
    public AttendanceRecord checkOut(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalTime nowTime = now.toLocalTime();

        // 获取当前考勤规则
        AttendanceRule rule = getCurrentAttendanceRule();

        // 检查是否已经打卡
        AttendanceRecord record = getAttendanceRecordByUserIdAndDate(userId, today);
        if (record == null) {
            record = new AttendanceRecord();
            record.setUserId(userId);
            record.setDate(today);
            record.setCreateTime(now);
        }

        // 设置下班时间
        record.setCheckOutTime(now);

        // 计算工作时长
        if (record.getCheckInTime() != null) {
            Duration duration = Duration.between(record.getCheckInTime(), now);
            double hours = duration.toMinutes() / 60.0;
            record.setWorkHours(BigDecimal.valueOf(hours));
        }

        // 计算状态
        String status = record.getStatus() != null ? record.getStatus() : "NORMAL";
        if (rule != null && nowTime.isBefore(rule.getEarlyLeaveThreshold())) {
            status = "EARLY_LEAVE";
        }
        record.setStatus(status);

        record.setUpdateTime(now);
        saveOrUpdate(record);
        return record;
    }

    @Override
    public AttendanceRecord updateAttendanceRecord(AttendanceRecord attendanceRecord) {
        attendanceRecord.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(attendanceRecord);
        return attendanceRecord;
    }

    @Override
    public void deleteAttendanceRecord(Long id) {
        baseMapper.deleteById(id);
    }

    /**
     * 获取当前启用的考勤规则
     * @return 考勤规则
     */
    private AttendanceRule getCurrentAttendanceRule() {
        LambdaQueryWrapper<AttendanceRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AttendanceRule::getIsEnabled, true);
        return attendanceRuleMapper.selectOne(queryWrapper);
    }
}

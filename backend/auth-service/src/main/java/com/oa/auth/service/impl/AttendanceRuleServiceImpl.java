package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.AttendanceRule;
import com.oa.auth.repository.AttendanceRuleMapper;
import com.oa.auth.service.AttendanceRuleService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 考勤规则服务实现
 */
@Service
public class AttendanceRuleServiceImpl extends ServiceImpl<AttendanceRuleMapper, AttendanceRule> implements AttendanceRuleService {

    @Override
    public List<AttendanceRule> getAllAttendanceRules() {
        return baseMapper.selectList(null);
    }

    @Override
    public AttendanceRule getEnabledAttendanceRule() {
        LambdaQueryWrapper<AttendanceRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AttendanceRule::getIsEnabled, true);
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public AttendanceRule createAttendanceRule(AttendanceRule attendanceRule) {
        // 设置默认值
        if (attendanceRule.getIsEnabled() == null) {
            attendanceRule.setIsEnabled(false);
        }
        attendanceRule.setCreateTime(LocalDateTime.now());
        attendanceRule.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(attendanceRule);
        return attendanceRule;
    }

    @Override
    public AttendanceRule updateAttendanceRule(AttendanceRule attendanceRule) {
        attendanceRule.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(attendanceRule);
        return attendanceRule;
    }

    @Override
    public void deleteAttendanceRule(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public AttendanceRule toggleAttendanceRuleStatus(Long id, Boolean enabled) {
        AttendanceRule attendanceRule = baseMapper.selectById(id);
        if (attendanceRule != null) {
            if (enabled) {
                // 禁用其他所有规则
                LambdaQueryWrapper<AttendanceRule> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.ne(AttendanceRule::getId, id);
                queryWrapper.eq(AttendanceRule::getIsEnabled, true);
                List<AttendanceRule> enabledRules = baseMapper.selectList(queryWrapper);
                for (AttendanceRule rule : enabledRules) {
                    rule.setIsEnabled(false);
                    rule.setUpdateTime(LocalDateTime.now());
                    baseMapper.updateById(rule);
                }
            }
            attendanceRule.setIsEnabled(enabled);
            attendanceRule.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(attendanceRule);
        }
        return attendanceRule;
    }
}

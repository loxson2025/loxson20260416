package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.QuickEntry;
import com.oa.auth.repository.QuickEntryMapper;
import com.oa.auth.service.QuickEntryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 快捷入口服务实现
 */
@Service
public class QuickEntryServiceImpl extends ServiceImpl<QuickEntryMapper, QuickEntry> implements QuickEntryService {

    @Override
    public List<QuickEntry> getEnabledQuickEntries() {
        LambdaQueryWrapper<QuickEntry> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(QuickEntry::getIsEnabled, true);
        queryWrapper.orderByAsc(QuickEntry::getOrderNum);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public QuickEntry createQuickEntry(QuickEntry quickEntry) {
        // 设置默认值
        if (quickEntry.getOrderNum() == null) {
            quickEntry.setOrderNum(0);
        }
        if (quickEntry.getIsEnabled() == null) {
            quickEntry.setIsEnabled(true);
        }
        quickEntry.setCreateTime(LocalDateTime.now());
        quickEntry.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(quickEntry);
        return quickEntry;
    }

    @Override
    public QuickEntry updateQuickEntry(QuickEntry quickEntry) {
        quickEntry.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(quickEntry);
        return quickEntry;
    }

    @Override
    public void deleteQuickEntry(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public QuickEntry toggleQuickEntryStatus(Long id, Boolean enabled) {
        QuickEntry quickEntry = baseMapper.selectById(id);
        if (quickEntry != null) {
            quickEntry.setIsEnabled(enabled);
            quickEntry.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(quickEntry);
        }
        return quickEntry;
    }
}

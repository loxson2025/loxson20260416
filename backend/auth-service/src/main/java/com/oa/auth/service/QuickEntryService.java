package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.QuickEntry;

import java.util.List;

/**
 * 快捷入口服务接口
 */
public interface QuickEntryService extends IService<QuickEntry> {

    /**
     * 获取所有启用的快捷入口
     * @return 快捷入口列表
     */
    List<QuickEntry> getEnabledQuickEntries();

    /**
     * 创建快捷入口
     * @param quickEntry 快捷入口信息
     * @return 创建的快捷入口
     */
    QuickEntry createQuickEntry(QuickEntry quickEntry);

    /**
     * 更新快捷入口
     * @param quickEntry 快捷入口信息
     * @return 更新后的快捷入口
     */
    QuickEntry updateQuickEntry(QuickEntry quickEntry);

    /**
     * 删除快捷入口
     * @param id 快捷入口ID
     */
    void deleteQuickEntry(Long id);

    /**
     * 启用/禁用快捷入口
     * @param id 快捷入口ID
     * @param enabled 是否启用
     * @return 更新后的快捷入口
     */
    QuickEntry toggleQuickEntryStatus(Long id, Boolean enabled);
}

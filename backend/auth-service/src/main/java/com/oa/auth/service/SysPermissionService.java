package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.Permission;

import java.util.List;

/**
 * 系统权限服务接口
 */
public interface SysPermissionService extends IService<Permission> {

    /**
     * 获取所有权限
     * @return 权限列表
     */
    List<Permission> getAllPermissions();

    /**
     * 根据模块获取权限
     * @param moduleName 模块名称
     * @return 权限列表
     */
    List<Permission> getPermissionsByModule(String moduleName);

    /**
     * 搜索权限
     * @param keyword 关键词
     * @return 权限列表
     */
    List<Permission> searchPermissions(String keyword);

    /**
     * 创建权限
     * @param permission 权限信息
     * @return 创建的权限
     */
    Permission createPermission(Permission permission);

    /**
     * 更新权限
     * @param permission 权限信息
     * @return 更新后的权限
     */
    Permission updatePermission(Permission permission);

    /**
     * 删除权限
     * @param id 权限ID
     */
    void deletePermission(Long id);
}

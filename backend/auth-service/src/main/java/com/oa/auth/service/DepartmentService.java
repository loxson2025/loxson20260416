package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.Department;
import java.util.List;

/**
 * 部门服务接口
 */
public interface DepartmentService extends IService<Department> {

    /**
     * 获取所有部门
     * @return 部门列表
     */
    List<Department> getAllDepartments();

    /**
     * 根据ID获取部门
     * @param id 部门ID
     * @return 部门信息
     */
    Department getDepartmentById(Long id);

    /**
     * 创建部门
     * @param department 部门信息
     * @return 创建的部门
     */
    Department createDepartment(Department department);

    /**
     * 更新部门
     * @param department 部门信息
     * @return 更新后的部门
     */
    Department updateDepartment(Department department);

    /**
     * 删除部门
     * @param id 部门ID
     */
    void deleteDepartment(Long id);

    /**
     * 获取部门树
     * @return 部门树
     */
    List<Department> getDepartmentTree();

    /**
     * 获取指定部门的子部门
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<Department> getChildDepartments(Long parentId);
}

package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Department;
import com.oa.auth.repository.DepartmentMapper;
import com.oa.auth.service.SysDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统部门服务实现
 */
@Service
public class SysDepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements SysDepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public List<Department> getAllDepartments() {
        return departmentMapper.selectList(null);
    }

    @Override
    public List<Department> getDepartmentTree() {
        List<Department> departments = getAllDepartments();
        Map<Long, Department> departmentMap = new HashMap<>();
        List<Department> rootDepartments = new ArrayList<>();

        // 构建部门映射
        for (Department department : departments) {
            department.setChildren(new ArrayList<>());
            departmentMap.put(department.getId(), department);
        }

        // 构建部门树
        for (Department department : departments) {
            if (department.getParentId() == null) {
                rootDepartments.add(department);
            } else {
                Department parent = departmentMap.get(department.getParentId());
                if (parent != null) {
                    parent.getChildren().add(department);
                }
            }
        }

        return rootDepartments;
    }

    @Override
    public List<Department> getChildDepartments(Long parentId) {
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getParentId, parentId);
        return departmentMapper.selectList(queryWrapper);
    }

    @Override
    public List<Department> searchDepartments(String keyword) {
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Department::getDepartmentName, keyword);
        return departmentMapper.selectList(queryWrapper);
    }

    @Override
    public Department createDepartment(Department department) {
        // 计算部门级别
        if (department.getParentId() == null) {
            department.setLevel(1);
        } else {
            Department parent = departmentMapper.selectById(department.getParentId());
            if (parent != null) {
                department.setLevel(parent.getLevel() + 1);
            } else {
                department.setLevel(1);
            }
        }

        department.setCreateTime(LocalDateTime.now());
        department.setUpdateTime(LocalDateTime.now());
        departmentMapper.insert(department);
        return department;
    }

    @Override
    public Department updateDepartment(Department department) {
        department.setUpdateTime(LocalDateTime.now());
        departmentMapper.updateById(department);
        return department;
    }

    @Override
    public void deleteDepartment(Long id) {
        // 检查是否有子部门
        List<Department> childDepartments = getChildDepartments(id);
        if (!childDepartments.isEmpty()) {
            throw new RuntimeException("该部门下存在子部门，无法删除");
        }

        departmentMapper.deleteById(id);
    }
}

package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Department;
import com.oa.auth.repository.DepartmentMapper;
import com.oa.auth.service.DepartmentService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {

    @Override
    public List<Department> getAllDepartments() {
        return baseMapper.selectList(null);
    }

    @Override
    public Department getDepartmentById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Department createDepartment(Department department) {
        // 计算部门层级
        if (department.getParentId() != null) {
            Department parent = baseMapper.selectById(department.getParentId());
            if (parent != null) {
                department.setLevel(parent.getLevel() + 1);
            }
        } else {
            department.setLevel(1);
        }
        baseMapper.insert(department);
        return department;
    }

    @Override
    public Department updateDepartment(Department department) {
        // 计算部门层级
        if (department.getParentId() != null) {
            Department parent = baseMapper.selectById(department.getParentId());
            if (parent != null) {
                department.setLevel(parent.getLevel() + 1);
            }
        } else {
            department.setLevel(1);
        }
        baseMapper.updateById(department);
        return department;
    }

    @Override
    public void deleteDepartment(Long id) {
        // 检查部门是否有子部门
        LambdaQueryWrapper<Department> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Department::getParentId, id);
        long count = baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("部门下有子部门，无法删除");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<Department> getDepartmentTree() {
        // 获取所有部门
        List<Department> departments = baseMapper.selectList(null);
        
        // 构建部门树
        Map<Long, Department> departmentMap = departments.stream()
                .collect(Collectors.toMap(Department::getId, department -> department));
        
        List<Department> rootDepartments = new ArrayList<>();
        
        for (Department department : departments) {
            if (department.getParentId() == null) {
                // 根部门
                rootDepartments.add(department);
            } else {
                // 子部门，添加到父部门的子部门列表
                Department parent = departmentMap.get(department.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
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
        return baseMapper.selectList(queryWrapper);
    }
}

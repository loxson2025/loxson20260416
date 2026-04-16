package com.oa.auth.controller;

import com.oa.auth.entity.Department;
import com.oa.auth.service.SysDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统部门控制器
 */
@RestController
@RequestMapping("/sys/departments")
public class SysDepartmentController {

    @Autowired
    private SysDepartmentService sysDepartmentService;

    /**
     * 获取所有部门
     * @return 部门列表
     */
    @GetMapping
    public ResponseEntity<List<Department>> getAllDepartments() {
        List<Department> departments = sysDepartmentService.getAllDepartments();
        return ResponseEntity.ok(departments);
    }

    /**
     * 获取部门树
     * @return 部门树
     */
    @GetMapping("/tree")
    public ResponseEntity<List<Department>> getDepartmentTree() {
        List<Department> departments = sysDepartmentService.getDepartmentTree();
        return ResponseEntity.ok(departments);
    }

    /**
     * 获取子部门列表
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    @GetMapping("/parent/{parentId}")
    public ResponseEntity<List<Department>> getChildDepartments(@PathVariable Long parentId) {
        List<Department> departments = sysDepartmentService.getChildDepartments(parentId);
        return ResponseEntity.ok(departments);
    }

    /**
     * 搜索部门
     * @param keyword 关键词
     * @return 部门列表
     */
    @GetMapping("/search")
    public ResponseEntity<List<Department>> searchDepartments(@RequestParam String keyword) {
        List<Department> departments = sysDepartmentService.searchDepartments(keyword);
        return ResponseEntity.ok(departments);
    }

    /**
     * 获取部门详情
     * @param id 部门ID
     * @return 部门详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getDepartmentById(@PathVariable Long id) {
        try {
            Department department = sysDepartmentService.getById(id);
            if (department != null) {
                return ResponseEntity.ok(department);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("部门不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 创建部门
     * @param department 部门信息
     * @return 创建的部门
     */
    @PostMapping
    public ResponseEntity<?> createDepartment(@RequestBody Department department) {
        try {
            Department createdDepartment = sysDepartmentService.createDepartment(department);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdDepartment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新部门
     * @param id 部门ID
     * @param department 部门信息
     * @return 更新后的部门
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateDepartment(@PathVariable Long id, @RequestBody Department department) {
        try {
            department.setId(id);
            Department updatedDepartment = sysDepartmentService.updateDepartment(department);
            return ResponseEntity.ok(updatedDepartment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除部门
     * @param id 部门ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDepartment(@PathVariable Long id) {
        try {
            sysDepartmentService.deleteDepartment(id);
            return ResponseEntity.ok("部门删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

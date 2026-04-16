package com.oa.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.auth.entity.Todo;
import com.oa.auth.repository.TodoMapper;
import com.oa.auth.service.TodoService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 待办事项服务实现
 */
@Service
public class TodoServiceImpl extends ServiceImpl<TodoMapper, Todo> implements TodoService {

    @Override
    public List<Todo> getTodosByUserId(Long userId) {
        LambdaQueryWrapper<Todo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Todo::getUserId, userId);
        queryWrapper.orderByDesc(Todo::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<Todo> getTodosByUserIdAndStatus(Long userId, String status) {
        LambdaQueryWrapper<Todo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Todo::getUserId, userId);
        queryWrapper.eq(Todo::getStatus, status);
        queryWrapper.orderByDesc(Todo::getCreateTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public Todo createTodo(Todo todo) {
        // 设置默认值
        if (todo.getStatus() == null) {
            todo.setStatus("PENDING");
        }
        if (todo.getPriority() == null) {
            todo.setPriority("NORMAL");
        }
        todo.setCreateTime(LocalDateTime.now());
        todo.setUpdateTime(LocalDateTime.now());
        baseMapper.insert(todo);
        return todo;
    }

    @Override
    public Todo updateTodo(Todo todo) {
        todo.setUpdateTime(LocalDateTime.now());
        baseMapper.updateById(todo);
        return todo;
    }

    @Override
    public void deleteTodo(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public Todo completeTodo(Long id) {
        Todo todo = baseMapper.selectById(id);
        if (todo != null) {
            todo.setStatus("COMPLETED");
            todo.setCompletedTime(LocalDateTime.now());
            todo.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(todo);
        }
        return todo;
    }

    @Override
    public Todo reopenTodo(Long id) {
        Todo todo = baseMapper.selectById(id);
        if (todo != null) {
            todo.setStatus("PENDING");
            todo.setCompletedTime(null);
            todo.setUpdateTime(LocalDateTime.now());
            baseMapper.updateById(todo);
        }
        return todo;
    }
}

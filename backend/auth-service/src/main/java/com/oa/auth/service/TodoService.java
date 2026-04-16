package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.Todo;

import java.util.List;

/**
 * 待办事项服务接口
 */
public interface TodoService extends IService<Todo> {

    /**
     * 获取用户的待办事项列表
     * @param userId 用户ID
     * @return 待办事项列表
     */
    List<Todo> getTodosByUserId(Long userId);

    /**
     * 获取用户的待办事项列表（按状态筛选）
     * @param userId 用户ID
     * @param status 状态
     * @return 待办事项列表
     */
    List<Todo> getTodosByUserIdAndStatus(Long userId, String status);

    /**
     * 创建待办事项
     * @param todo 待办事项信息
     * @return 创建的待办事项
     */
    Todo createTodo(Todo todo);

    /**
     * 更新待办事项
     * @param todo 待办事项信息
     * @return 更新后的待办事项
     */
    Todo updateTodo(Todo todo);

    /**
     * 删除待办事项
     * @param id 待办事项ID
     */
    void deleteTodo(Long id);

    /**
     * 完成待办事项
     * @param id 待办事项ID
     * @return 完成后的待办事项
     */
    Todo completeTodo(Long id);

    /**
     * 重新打开待办事项
     * @param id 待办事项ID
     * @return 重新打开后的待办事项
     */
    Todo reopenTodo(Long id);
}

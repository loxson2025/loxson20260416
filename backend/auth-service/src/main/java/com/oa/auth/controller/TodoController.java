package com.oa.auth.controller;

import com.oa.auth.entity.Todo;
import com.oa.auth.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 待办事项控制器
 */
@RestController
@RequestMapping("/todos")
public class TodoController {

    @Autowired
    private TodoService todoService;

    /**
     * 获取用户的待办事项列表
     * @param userId 用户ID
     * @return 待办事项列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Todo>> getTodosByUserId(@PathVariable Long userId) {
        List<Todo> todos = todoService.getTodosByUserId(userId);
        return ResponseEntity.ok(todos);
    }

    /**
     * 获取用户的待办事项列表（按状态筛选）
     * @param userId 用户ID
     * @param status 状态
     * @return 待办事项列表
     */
    @GetMapping("/user/{userId}/status/{status}")
    public ResponseEntity<List<Todo>> getTodosByUserIdAndStatus(@PathVariable Long userId, @PathVariable String status) {
        List<Todo> todos = todoService.getTodosByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(todos);
    }

    /**
     * 创建待办事项
     * @param todo 待办事项信息
     * @return 创建的待办事项
     */
    @PostMapping
    public ResponseEntity<?> createTodo(@RequestBody Todo todo) {
        try {
            Todo createdTodo = todoService.createTodo(todo);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTodo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新待办事项
     * @param id 待办事项ID
     * @param todo 待办事项信息
     * @return 更新后的待办事项
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTodo(@PathVariable Long id, @RequestBody Todo todo) {
        try {
            todo.setId(id);
            Todo updatedTodo = todoService.updateTodo(todo);
            return ResponseEntity.ok(updatedTodo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除待办事项
     * @param id 待办事项ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTodo(@PathVariable Long id) {
        try {
            todoService.deleteTodo(id);
            return ResponseEntity.ok("待办事项删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 完成待办事项
     * @param id 待办事项ID
     * @return 完成后的待办事项
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeTodo(@PathVariable Long id) {
        try {
            Todo completedTodo = todoService.completeTodo(id);
            return ResponseEntity.ok(completedTodo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 重新打开待办事项
     * @param id 待办事项ID
     * @return 重新打开后的待办事项
     */
    @PutMapping("/{id}/reopen")
    public ResponseEntity<?> reopenTodo(@PathVariable Long id) {
        try {
            Todo reopenedTodo = todoService.reopenTodo(id);
            return ResponseEntity.ok(reopenedTodo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 待办事项实体类
 */
@Data
@TableName("sys_todo")
public class Todo {
    /**
     * 待办事项ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 状态：PENDING（待处理），COMPLETED（已完成）
     */
    private String status;

    /**
     * 优先级：LOW（低），NORMAL（中），HIGH（高），URGENT（紧急）
     */
    private String priority;

    /**
     * 截止日期
     */
    private LocalDateTime dueDate;

    /**
     * 完成时间
     */
    private LocalDateTime completedTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

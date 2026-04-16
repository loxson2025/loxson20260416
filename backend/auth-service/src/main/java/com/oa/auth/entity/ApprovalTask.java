package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批任务实体类
 */
@Data
@TableName("sys_approval_task")
public class ApprovalTask {
    /**
     * 审批任务ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 实例ID
     */
    private Long instanceId;

    /**
     * 节点ID
     */
    private Long nodeId;

    /**
     * 审批人ID
     */
    private Long assigneeId;

    /**
     * 状态：PENDING, APPROVED, REJECTED
     */
    private String status;

    /**
     * 审批意见
     */
    private String comment;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

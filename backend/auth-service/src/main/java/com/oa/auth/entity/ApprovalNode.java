package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批节点实体类
 */
@Data
@TableName("sys_approval_node")
public class ApprovalNode {
    /**
     * 审批节点ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 节点名称
     */
    private String name;

    /**
     * 节点类型：START, APPROVE, CC, END
     */
    private String nodeType;

    /**
     * 审批人类型：USER, ROLE, DEPARTMENT_MANAGER
     */
    private String approverType;

    /**
     * 审批人ID
     */
    private Long approverId;

    /**
     * 排序号
     */
    private Integer orderNum;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批实例实体类
 */
@Data
@TableName("sys_approval_instance")
public class ApprovalInstance {
    /**
     * 审批实例ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 流程ID
     */
    private Long flowId;

    /**
     * 审批类型ID
     */
    private Long approvalTypeId;

    /**
     * 申请人ID
     */
    private Long applicantId;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 状态：PENDING, APPROVED, REJECTED, CANCELLED
     */
    private String status;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 完成时间
     */
    private LocalDateTime completeTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

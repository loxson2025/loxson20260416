package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 请假申请实体类
 */
@Data
@TableName("sys_leave_application")
public class LeaveApplication {
    /**
     * 请假申请ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 请假类型：ANNUAL, SICK, PERSONAL, MATERNITY, PATERNITY
     */
    private String leaveType;

    /**
     * 请假原因
     */
    private String reason;

    /**
     * 状态：PENDING, APPROVED, REJECTED
     */
    private String status;

    /**
     * 审批实例ID
     */
    private Long approvalInstanceId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

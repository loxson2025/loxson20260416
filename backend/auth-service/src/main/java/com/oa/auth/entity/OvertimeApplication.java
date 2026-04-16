package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 加班申请实体类
 */
@Data
@TableName("sys_overtime_application")
public class OvertimeApplication {
    /**
     * 加班申请ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 日期
     */
    private LocalDate date;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 加班时长
     */
    private BigDecimal hours;

    /**
     * 加班原因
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

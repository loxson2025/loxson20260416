package com.oa.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 考勤记录实体类
 */
@Data
@TableName("sys_attendance_record")
public class AttendanceRecord {
    /**
     * 考勤记录ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 打卡时间
     */
    private LocalDateTime checkInTime;

    /**
     * 下班时间
     */
    private LocalDateTime checkOutTime;

    /**
     * 日期
     */
    private LocalDate date;

    /**
     * 状态：NORMAL, LATE, EARLY_LEAVE, ABSENT, HOLIDAY
     */
    private String status;

    /**
     * 工作时长
     */
    private BigDecimal workHours;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

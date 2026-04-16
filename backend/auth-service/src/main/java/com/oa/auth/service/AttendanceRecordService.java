package com.oa.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.oa.auth.entity.AttendanceRecord;

import java.time.LocalDate;
import java.util.List;

/**
 * 考勤记录服务接口
 */
public interface AttendanceRecordService extends IService<AttendanceRecord> {

    /**
     * 获取用户的考勤记录列表
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 考勤记录列表
     */
    List<AttendanceRecord> getAttendanceRecordsByUserId(Long userId, LocalDate startDate, LocalDate endDate);

    /**
     * 获取用户指定日期的考勤记录
     * @param userId 用户ID
     * @param date 日期
     * @return 考勤记录
     */
    AttendanceRecord getAttendanceRecordByUserIdAndDate(Long userId, LocalDate date);

    /**
     * 打卡
     * @param userId 用户ID
     * @return 考勤记录
     */
    AttendanceRecord checkIn(Long userId);

    /**
     * 下班打卡
     * @param userId 用户ID
     * @return 考勤记录
     */
    AttendanceRecord checkOut(Long userId);

    /**
     * 更新考勤记录
     * @param attendanceRecord 考勤记录信息
     * @return 更新后的考勤记录
     */
    AttendanceRecord updateAttendanceRecord(AttendanceRecord attendanceRecord);

    /**
     * 删除考勤记录
     * @param id 考勤记录ID
     */
    void deleteAttendanceRecord(Long id);
}

package com.oa.auth.controller;

import com.oa.auth.entity.AttendanceRecord;
import com.oa.auth.service.AttendanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 考勤记录控制器
 */
@RestController
@RequestMapping("/attendance/records")
public class AttendanceRecordController {

    @Autowired
    private AttendanceRecordService attendanceRecordService;

    /**
     * 获取所有考勤记录
     * @return 考勤记录列表
     */
    @GetMapping
    public ResponseEntity<List<AttendanceRecord>> getAllAttendanceRecords() {
        List<AttendanceRecord> records = attendanceRecordService.list();
        return ResponseEntity.ok(records);
    }

    /**
     * 获取用户的考勤记录列表
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 考勤记录列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AttendanceRecord>> getAttendanceRecordsByUserId(@PathVariable Long userId, @RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        List<AttendanceRecord> records = attendanceRecordService.getAttendanceRecordsByUserId(userId, startDate, endDate);
        return ResponseEntity.ok(records);
    }

    /**
     * 获取用户指定日期的考勤记录
     * @param userId 用户ID
     * @param date 日期
     * @return 考勤记录
     */
    @GetMapping("/user/{userId}/date/{date}")
    public ResponseEntity<AttendanceRecord> getAttendanceRecordByUserIdAndDate(@PathVariable Long userId, @PathVariable LocalDate date) {
        AttendanceRecord record = attendanceRecordService.getAttendanceRecordByUserIdAndDate(userId, date);
        return ResponseEntity.ok(record);
    }

    /**
     * 打卡
     * @param userId 用户ID
     * @return 考勤记录
     */
    @PostMapping("/check-in/{userId}")
    public ResponseEntity<?> checkIn(@PathVariable Long userId) {
        try {
            AttendanceRecord record = attendanceRecordService.checkIn(userId);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 下班打卡
     * @param userId 用户ID
     * @return 考勤记录
     */
    @PostMapping("/check-out/{userId}")
    public ResponseEntity<?> checkOut(@PathVariable Long userId) {
        try {
            AttendanceRecord record = attendanceRecordService.checkOut(userId);
            return ResponseEntity.ok(record);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 更新考勤记录
     * @param id 考勤记录ID
     * @param attendanceRecord 考勤记录信息
     * @return 更新后的考勤记录
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAttendanceRecord(@PathVariable Long id, @RequestBody AttendanceRecord attendanceRecord) {
        try {
            attendanceRecord.setId(id);
            AttendanceRecord updatedRecord = attendanceRecordService.updateAttendanceRecord(attendanceRecord);
            return ResponseEntity.ok(updatedRecord);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * 删除考勤记录
     * @param id 考勤记录ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAttendanceRecord(@PathVariable Long id) {
        try {
            attendanceRecordService.deleteAttendanceRecord(id);
            return ResponseEntity.ok("考勤记录删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

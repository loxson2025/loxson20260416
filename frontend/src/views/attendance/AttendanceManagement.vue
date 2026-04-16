<template>
  <div class="attendance-management-container">
    <h2>考勤管理</h2>
    
    <!-- 标签页 -->
    <el-tabs v-model="activeTab">
      <el-tab-pane label="考勤记录" name="attendanceRecord">
        <attendance-record-management />
      </el-tab-pane>
      <el-tab-pane label="请假申请" name="leaveApplication">
        <leave-application-management />
      </el-tab-pane>
      <el-tab-pane label="加班申请" name="overtimeApplication">
        <overtime-application-management />
      </el-tab-pane>
      <el-tab-pane label="考勤规则" name="attendanceRule">
        <attendance-rule-management />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AttendanceRecordManagement from './AttendanceRecordManagement.vue'
import LeaveApplicationManagement from './LeaveApplicationManagement.vue'
import OvertimeApplicationManagement from './OvertimeApplicationManagement.vue'
import AttendanceRuleManagement from './AttendanceRuleManagement.vue'

const activeTab = ref('attendanceRecord')
</script>

<style scoped>
.attendance-management-container {
  padding: 20px;
}
</style>

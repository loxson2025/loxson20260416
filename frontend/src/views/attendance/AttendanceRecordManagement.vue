<template>
  <div class="attendance-record-management-container">
    <!-- 搜索和筛选 -->
    <div class="search-filter-container">
      <el-input v-model="searchKeyword" placeholder="搜索员工姓名" style="width: 200px; margin-right: 10px">
        <template #append>
          <el-button @click="searchAttendanceRecords">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-date-picker
        v-model="dateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        style="width: 300px; margin-right: 10px"
      />
      <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 150px; margin-right: 10px">
        <el-option label="全部" value=""></el-option>
        <el-option label="正常" value="NORMAL"></el-option>
        <el-option label="迟到" value="LATE"></el-option>
        <el-option label="早退" value="EARLY_LEAVE"></el-option>
        <el-option label="缺勤" value="ABSENT"></el-option>
      </el-select>
      <el-button type="primary" @click="handleExport">
        <el-icon><Download /></el-icon>
        <span>导出</span>
      </el-button>
    </div>
    
    <!-- 考勤记录列表 -->
    <el-table :data="attendanceRecords" style="width: 100%">
      <el-table-column prop="id" label="记录ID" width="100"></el-table-column>
      <el-table-column prop="employeeId" label="员工ID" width="100"></el-table-column>
      <el-table-column prop="employeeName" label="员工姓名" width="120"></el-table-column>
      <el-table-column prop="recordDate" label="记录日期" width="150"></el-table-column>
      <el-table-column prop="checkInTime" label="上班时间" width="150"></el-table-column>
      <el-table-column prop="checkOutTime" label="下班时间" width="150"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getTagType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleViewAttendanceRecord(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 查看考勤记录对话框 -->
    <el-dialog v-model="viewDialogVisible" title="考勤记录详情">
      <el-form :model="currentRecord" label-width="100px">
        <el-form-item label="记录ID">
          <el-input v-model="currentRecord.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="员工ID">
          <el-input v-model="currentRecord.employeeId" disabled></el-input>
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="currentRecord.employeeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="记录日期">
          <el-input v-model="currentRecord.recordDate" disabled></el-input>
        </el-form-item>
        <el-form-item label="上班时间">
          <el-input v-model="currentRecord.checkInTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="下班时间">
          <el-input v-model="currentRecord.checkOutTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="getTagType(currentRecord.status)" disabled>
            {{ getStatusText(currentRecord.status) }}
          </el-tag>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="currentRecord.description" type="textarea" disabled></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const attendanceRecords = ref([])
const currentRecord = ref({})
const searchKeyword = ref('')
const dateRange = ref([])
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const viewDialogVisible = ref(false)

// 获取考勤记录列表
const getAttendanceRecords = async () => {
  try {
    const response = await axios.get('/attendance/records', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        status: statusFilter.value,
        startDate: dateRange.value[0] ? dateRange.value[0] : undefined,
        endDate: dateRange.value[1] ? dateRange.value[1] : undefined
      }
    })
    attendanceRecords.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取考勤记录列表失败:', error)
  }
}

// 搜索考勤记录
const searchAttendanceRecords = () => {
  currentPage.value = 1
  getAttendanceRecords()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getAttendanceRecords()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getAttendanceRecords()
}

// 导出考勤记录
const handleExport = async () => {
  try {
    const response = await axios.get('/attendance/records/export', {
      params: {
        keyword: searchKeyword.value,
        status: statusFilter.value,
        startDate: dateRange.value[0] ? dateRange.value[0] : undefined,
        endDate: dateRange.value[1] ? dateRange.value[1] : undefined
      },
      responseType: 'blob'
    })
    
    // 创建下载链接
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `考勤记录_${new Date().toISOString().slice(0, 10)}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出考勤记录失败:', error)
    ElMessage.error('导出失败')
  }
}

// 查看考勤记录
const handleViewAttendanceRecord = (record) => {
  currentRecord.value = record
  viewDialogVisible.value = true
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    NORMAL: '正常',
    LATE: '迟到',
    EARLY_LEAVE: '早退',
    ABSENT: '缺勤'
  }
  return statusMap[status] || status
}

// 获取标签类型
const getTagType = (status) => {
  const typeMap = {
    NORMAL: 'success',
    LATE: 'warning',
    EARLY_LEAVE: 'warning',
    ABSENT: 'danger'
  }
  return typeMap[status] || 'info'
}

onMounted(() => {
  getAttendanceRecords()
})
</script>

<style scoped>
.attendance-record-management-container {
  padding: 20px;
}

.search-filter-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>

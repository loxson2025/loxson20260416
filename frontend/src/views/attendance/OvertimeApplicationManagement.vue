<template>
  <div class="overtime-application-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索加班申请" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchOvertimeApplications">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 150px; margin-right: 10px">
        <el-option label="全部" value=""></el-option>
        <el-option label="待审批" value="PENDING"></el-option>
        <el-option label="已通过" value="APPROVED"></el-option>
        <el-option label="已拒绝" value="REJECTED"></el-option>
      </el-select>
      <el-button type="primary" @click="handleAddOvertimeApplication">
        <el-icon><Plus /></el-icon>
        <span>添加加班申请</span>
      </el-button>
    </div>
    
    <!-- 加班申请列表 -->
    <el-table :data="overtimeApplications" style="width: 100%">
      <el-table-column prop="id" label="申请ID" width="100"></el-table-column>
      <el-table-column prop="employeeId" label="员工ID" width="100"></el-table-column>
      <el-table-column prop="employeeName" label="员工姓名" width="120"></el-table-column>
      <el-table-column prop="overtimeDate" label="加班日期" width="150"></el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="150"></el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="150"></el-table-column>
      <el-table-column prop="hours" label="加班时长" width="100"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : scope.row.status === 'APPROVED' ? 'success' : 'danger'">
            {{ scope.row.status === 'PENDING' ? '待审批' : scope.row.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="加班原因"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button v-if="scope.row.status === 'PENDING'" type="primary" size="small" @click="handleApproveOvertimeApplication(scope.row)">审批</el-button>
          <el-button type="info" size="small" @click="handleViewOvertimeApplication(scope.row)">查看</el-button>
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
    
    <!-- 添加/编辑加班申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="overtimeApplicationForm" :rules="overtimeApplicationRules" ref="overtimeApplicationFormRef" label-width="100px">
        <el-form-item label="员工ID" prop="employeeId">
          <el-input v-model="overtimeApplicationForm.employeeId"></el-input>
        </el-form-item>
        <el-form-item label="员工姓名" prop="employeeName">
          <el-input v-model="overtimeApplicationForm.employeeName"></el-input>
        </el-form-item>
        <el-form-item label="加班日期" prop="overtimeDate">
          <el-date-picker v-model="overtimeApplicationForm.overtimeDate" type="date" placeholder="请选择加班日期"></el-date-picker>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker v-model="overtimeApplicationForm.startTime" placeholder="请选择开始时间"></el-time-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker v-model="overtimeApplicationForm.endTime" placeholder="请选择结束时间"></el-time-picker>
        </el-form-item>
        <el-form-item label="加班时长" prop="hours">
          <el-input v-model="overtimeApplicationForm.hours" type="number"></el-input>
        </el-form-item>
        <el-form-item label="加班原因" prop="description">
          <el-input v-model="overtimeApplicationForm.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 审批加班申请对话框 -->
    <el-dialog v-model="approveDialogVisible" title="审批加班申请">
      <el-form :model="approveForm" :rules="approveRules" ref="approveFormRef" label-width="100px">
        <el-form-item label="员工姓名">
          <el-input v-model="currentOvertimeApplication.employeeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="加班日期">
          <el-input v-model="currentOvertimeApplication.overtimeDate" disabled></el-input>
        </el-form-item>
        <el-form-item label="加班时间">
          <el-input :value="`${currentOvertimeApplication.startTime} 至 ${currentOvertimeApplication.endTime}`" disabled></el-input>
        </el-form-item>
        <el-form-item label="加班时长">
          <el-input v-model="currentOvertimeApplication.hours" disabled></el-input>
        </el-form-item>
        <el-form-item label="加班原因">
          <el-input v-model="currentOvertimeApplication.description" type="textarea" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批结果" prop="status">
          <el-radio-group v-model="approveForm.status">
            <el-radio label="APPROVED">通过</el-radio>
            <el-radio label="REJECTED">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见" prop="comment">
          <el-input v-model="approveForm.comment" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="approveDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitApproval">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看加班申请对话框 -->
    <el-dialog v-model="viewDialogVisible" title="加班申请详情">
      <el-form :model="currentOvertimeApplication" label-width="100px">
        <el-form-item label="申请ID">
          <el-input v-model="currentOvertimeApplication.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="员工ID">
          <el-input v-model="currentOvertimeApplication.employeeId" disabled></el-input>
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="currentOvertimeApplication.employeeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="加班日期">
          <el-input v-model="currentOvertimeApplication.overtimeDate" disabled></el-input>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-input v-model="currentOvertimeApplication.startTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="结束时间">
          <el-input v-model="currentOvertimeApplication.endTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="加班时长">
          <el-input v-model="currentOvertimeApplication.hours" disabled></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="currentOvertimeApplication.status === 'PENDING' ? 'warning' : currentOvertimeApplication.status === 'APPROVED' ? 'success' : 'danger'" disabled>
            {{ currentOvertimeApplication.status === 'PENDING' ? '待审批' : currentOvertimeApplication.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="加班原因">
          <el-input v-model="currentOvertimeApplication.description" type="textarea" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="currentOvertimeApplication.comment" type="textarea" disabled></el-input>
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
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const overtimeApplications = ref([])
const currentOvertimeApplication = ref({})
const searchKeyword = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('添加加班申请')
const overtimeApplicationFormRef = ref(null)
const approveFormRef = ref(null)
const overtimeApplicationForm = reactive({
  id: null,
  employeeId: '',
  employeeName: '',
  overtimeDate: '',
  startTime: '',
  endTime: '',
  hours: 0,
  description: ''
})
const approveForm = reactive({
  status: 'APPROVED',
  comment: ''
})
const overtimeApplicationRules = {
  employeeId: [
    { required: true, message: '请输入员工ID', trigger: 'blur' }
  ],
  employeeName: [
    { required: true, message: '请输入员工姓名', trigger: 'blur' }
  ],
  overtimeDate: [
    { required: true, message: '请选择加班日期', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'blur' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'blur' }
  ],
  hours: [
    { required: true, message: '请输入加班时长', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入加班原因', trigger: 'blur' }
  ]
}
const approveRules = {
  status: [
    { required: true, message: '请选择审批结果', trigger: 'change' }
  ]
}

// 获取加班申请列表
const getOvertimeApplications = async () => {
  try {
    const response = await axios.get('/attendance/overtime-applications', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        status: statusFilter.value
      }
    })
    overtimeApplications.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取加班申请列表失败:', error)
  }
}

// 搜索加班申请
const searchOvertimeApplications = () => {
  currentPage.value = 1
  getOvertimeApplications()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getOvertimeApplications()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getOvertimeApplications()
}

// 添加加班申请
const handleAddOvertimeApplication = () => {
  dialogTitle.value = '添加加班申请'
  Object.assign(overtimeApplicationForm, {
    id: null,
    employeeId: '',
    employeeName: '',
    overtimeDate: '',
    startTime: '',
    endTime: '',
    hours: 0,
    description: ''
  })
  dialogVisible.value = true
}

// 审批加班申请
const handleApproveOvertimeApplication = (application) => {
  currentOvertimeApplication.value = application
  Object.assign(approveForm, {
    status: 'APPROVED',
    comment: ''
  })
  approveDialogVisible.value = true
}

// 查看加班申请
const handleViewOvertimeApplication = (application) => {
  currentOvertimeApplication.value = application
  viewDialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  try {
    await overtimeApplicationFormRef.value.validate()
    
    if (overtimeApplicationForm.id) {
      // 更新加班申请
      await axios.put(`/attendance/overtime-applications/${overtimeApplicationForm.id}`, overtimeApplicationForm)
      ElMessage.success('更新成功')
    } else {
      // 添加加班申请
      await axios.post('/attendance/overtime-applications', overtimeApplicationForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getOvertimeApplications()
  } catch (error) {
    console.error('保存加班申请失败:', error)
    ElMessage.error('保存失败')
  }
}

// 提交审批
const handleSubmitApproval = async () => {
  try {
    await approveFormRef.value.validate()
    
    // 提交审批
    await axios.put(`/attendance/overtime-applications/${currentOvertimeApplication.value.id}/approve`, {
      status: approveForm.status,
      comment: approveForm.comment
    })
    ElMessage.success('审批成功')
    
    approveDialogVisible.value = false
    getOvertimeApplications()
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败')
  }
}

onMounted(() => {
  getOvertimeApplications()
})
</script>

<style scoped>
.overtime-application-management-container {
  padding: 20px;
}

.search-add-container {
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

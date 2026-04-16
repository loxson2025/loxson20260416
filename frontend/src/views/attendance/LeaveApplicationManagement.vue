<template>
  <div class="leave-application-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索请假申请" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchLeaveApplications">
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
      <el-button type="primary" @click="handleAddLeaveApplication">
        <el-icon><Plus /></el-icon>
        <span>添加请假申请</span>
      </el-button>
    </div>
    
    <!-- 请假申请列表 -->
    <el-table :data="leaveApplications" style="width: 100%">
      <el-table-column prop="id" label="申请ID" width="100"></el-table-column>
      <el-table-column prop="employeeId" label="员工ID" width="100"></el-table-column>
      <el-table-column prop="employeeName" label="员工姓名" width="120"></el-table-column>
      <el-table-column prop="leaveType" label="请假类型" width="120">
        <template #default="scope">
          <el-tag>{{ scope.row.leaveType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startDate" label="开始日期" width="150"></el-table-column>
      <el-table-column prop="endDate" label="结束日期" width="150"></el-table-column>
      <el-table-column prop="days" label="请假天数" width="100"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : scope.row.status === 'APPROVED' ? 'success' : 'danger'">
            {{ scope.row.status === 'PENDING' ? '待审批' : scope.row.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="请假原因"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button v-if="scope.row.status === 'PENDING'" type="primary" size="small" @click="handleApproveLeaveApplication(scope.row)">审批</el-button>
          <el-button type="info" size="small" @click="handleViewLeaveApplication(scope.row)">查看</el-button>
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
    
    <!-- 添加/编辑请假申请对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="leaveApplicationForm" :rules="leaveApplicationRules" ref="leaveApplicationFormRef" label-width="100px">
        <el-form-item label="员工ID" prop="employeeId">
          <el-input v-model="leaveApplicationForm.employeeId"></el-input>
        </el-form-item>
        <el-form-item label="员工姓名" prop="employeeName">
          <el-input v-model="leaveApplicationForm.employeeName"></el-input>
        </el-form-item>
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="leaveApplicationForm.leaveType" placeholder="请选择请假类型">
            <el-option label="年假" value="ANNUAL_LEAVE"></el-option>
            <el-option label="病假" value="SICK_LEAVE"></el-option>
            <el-option label="事假" value="PERSONAL_LEAVE"></el-option>
            <el-option label="婚假" value="MARRIAGE_LEAVE"></el-option>
            <el-option label="产假" value="MATERNITY_LEAVE"></el-option>
            <el-option label="其他" value="OTHER"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="leaveApplicationForm.startDate" type="date" placeholder="请选择开始日期"></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="leaveApplicationForm.endDate" type="date" placeholder="请选择结束日期"></el-date-picker>
        </el-form-item>
        <el-form-item label="请假天数" prop="days">
          <el-input v-model="leaveApplicationForm.days" type="number"></el-input>
        </el-form-item>
        <el-form-item label="请假原因" prop="description">
          <el-input v-model="leaveApplicationForm.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 审批请假申请对话框 -->
    <el-dialog v-model="approveDialogVisible" title="审批请假申请">
      <el-form :model="approveForm" :rules="approveRules" ref="approveFormRef" label-width="100px">
        <el-form-item label="员工姓名">
          <el-input v-model="currentLeaveApplication.employeeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="请假类型">
          <el-input v-model="currentLeaveApplication.leaveType" disabled></el-input>
        </el-form-item>
        <el-form-item label="请假时间">
          <el-input :value="`${currentLeaveApplication.startDate} 至 ${currentLeaveApplication.endDate}`" disabled></el-input>
        </el-form-item>
        <el-form-item label="请假天数">
          <el-input v-model="currentLeaveApplication.days" disabled></el-input>
        </el-form-item>
        <el-form-item label="请假原因">
          <el-input v-model="currentLeaveApplication.description" type="textarea" disabled></el-input>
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
    
    <!-- 查看请假申请对话框 -->
    <el-dialog v-model="viewDialogVisible" title="请假申请详情">
      <el-form :model="currentLeaveApplication" label-width="100px">
        <el-form-item label="申请ID">
          <el-input v-model="currentLeaveApplication.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="员工ID">
          <el-input v-model="currentLeaveApplication.employeeId" disabled></el-input>
        </el-form-item>
        <el-form-item label="员工姓名">
          <el-input v-model="currentLeaveApplication.employeeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="请假类型">
          <el-input v-model="currentLeaveApplication.leaveType" disabled></el-input>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-input v-model="currentLeaveApplication.startDate" disabled></el-input>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-input v-model="currentLeaveApplication.endDate" disabled></el-input>
        </el-form-item>
        <el-form-item label="请假天数">
          <el-input v-model="currentLeaveApplication.days" disabled></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="currentLeaveApplication.status === 'PENDING' ? 'warning' : currentLeaveApplication.status === 'APPROVED' ? 'success' : 'danger'" disabled>
            {{ currentLeaveApplication.status === 'PENDING' ? '待审批' : currentLeaveApplication.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="请假原因">
          <el-input v-model="currentLeaveApplication.description" type="textarea" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="currentLeaveApplication.comment" type="textarea" disabled></el-input>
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

const leaveApplications = ref([])
const currentLeaveApplication = ref({})
const searchKeyword = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const approveDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('添加请假申请')
const leaveApplicationFormRef = ref(null)
const approveFormRef = ref(null)
const leaveApplicationForm = reactive({
  id: null,
  employeeId: '',
  employeeName: '',
  leaveType: '',
  startDate: '',
  endDate: '',
  days: 0,
  description: ''
})
const approveForm = reactive({
  status: 'APPROVED',
  comment: ''
})
const leaveApplicationRules = {
  employeeId: [
    { required: true, message: '请输入员工ID', trigger: 'blur' }
  ],
  employeeName: [
    { required: true, message: '请输入员工姓名', trigger: 'blur' }
  ],
  leaveType: [
    { required: true, message: '请选择请假类型', trigger: 'blur' }
  ],
  startDate: [
    { required: true, message: '请选择开始日期', trigger: 'blur' }
  ],
  endDate: [
    { required: true, message: '请选择结束日期', trigger: 'blur' }
  ],
  days: [
    { required: true, message: '请输入请假天数', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入请假原因', trigger: 'blur' }
  ]
}
const approveRules = {
  status: [
    { required: true, message: '请选择审批结果', trigger: 'change' }
  ]
}

// 获取请假申请列表
const getLeaveApplications = async () => {
  try {
    const response = await axios.get('/attendance/leave-applications', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        status: statusFilter.value
      }
    })
    leaveApplications.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取请假申请列表失败:', error)
  }
}

// 搜索请假申请
const searchLeaveApplications = () => {
  currentPage.value = 1
  getLeaveApplications()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getLeaveApplications()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getLeaveApplications()
}

// 添加请假申请
const handleAddLeaveApplication = () => {
  dialogTitle.value = '添加请假申请'
  Object.assign(leaveApplicationForm, {
    id: null,
    employeeId: '',
    employeeName: '',
    leaveType: '',
    startDate: '',
    endDate: '',
    days: 0,
    description: ''
  })
  dialogVisible.value = true
}

// 审批请假申请
const handleApproveLeaveApplication = (application) => {
  currentLeaveApplication.value = application
  Object.assign(approveForm, {
    status: 'APPROVED',
    comment: ''
  })
  approveDialogVisible.value = true
}

// 查看请假申请
const handleViewLeaveApplication = (application) => {
  currentLeaveApplication.value = application
  viewDialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  try {
    await leaveApplicationFormRef.value.validate()
    
    if (leaveApplicationForm.id) {
      // 更新请假申请
      await axios.put(`/attendance/leave-applications/${leaveApplicationForm.id}`, leaveApplicationForm)
      ElMessage.success('更新成功')
    } else {
      // 添加请假申请
      await axios.post('/attendance/leave-applications', leaveApplicationForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getLeaveApplications()
  } catch (error) {
    console.error('保存请假申请失败:', error)
    ElMessage.error('保存失败')
  }
}

// 提交审批
const handleSubmitApproval = async () => {
  try {
    await approveFormRef.value.validate()
    
    // 提交审批
    await axios.put(`/attendance/leave-applications/${currentLeaveApplication.value.id}/approve`, {
      status: approveForm.status,
      comment: approveForm.comment
    })
    ElMessage.success('审批成功')
    
    approveDialogVisible.value = false
    getLeaveApplications()
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败')
  }
}

onMounted(() => {
  getLeaveApplications()
})
</script>

<style scoped>
.leave-application-management-container {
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

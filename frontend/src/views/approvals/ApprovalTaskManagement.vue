<template>
  <div class="approval-task-management-container">
    <!-- 搜索和筛选 -->
    <div class="search-filter-container">
      <el-input v-model="searchKeyword" placeholder="搜索审批任务" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchApprovalTasks">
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
    </div>
    
    <!-- 审批任务列表 -->
    <el-table :data="approvalTasks" style="width: 100%">
      <el-table-column prop="id" label="任务ID" width="100"></el-table-column>
      <el-table-column prop="approvalInstance.instanceName" label="审批实例" width="150"></el-table-column>
      <el-table-column prop="approvalNode.nodeName" label="审批节点" width="150"></el-table-column>
      <el-table-column prop="assigneeId" label="审批人ID" width="100"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : scope.row.status === 'APPROVED' ? 'success' : 'danger'">
            {{ scope.row.status === 'PENDING' ? '待审批' : scope.row.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
      <el-table-column prop="updateTime" label="更新时间" width="180"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button v-if="scope.row.status === 'PENDING'" type="primary" size="small" @click="handleApprove(scope.row)">审批</el-button>
          <el-button type="info" size="small" @click="handleViewApprovalTask(scope.row)">查看</el-button>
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
    
    <!-- 审批对话框 -->
    <el-dialog v-model="approveDialogVisible" title="审批">
      <el-form :model="approveForm" :rules="approveRules" ref="approveFormRef" label-width="100px">
        <el-form-item label="审批实例">
          <el-input :value="currentTask.approvalInstance?.instanceName" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批节点">
          <el-input :value="currentTask.approvalNode?.nodeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批内容">
          <el-input :value="currentTask.approvalInstance?.content" type="textarea" disabled></el-input>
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
    
    <!-- 查看审批任务对话框 -->
    <el-dialog v-model="viewDialogVisible" title="审批任务详情">
      <el-form :model="currentTask" label-width="100px">
        <el-form-item label="任务ID">
          <el-input v-model="currentTask.id" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批实例">
          <el-input :value="currentTask.approvalInstance?.instanceName" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批节点">
          <el-input :value="currentTask.approvalNode?.nodeName" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批人ID">
          <el-input v-model="currentTask.assigneeId" disabled></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="currentTask.status === 'PENDING' ? 'warning' : currentTask.status === 'APPROVED' ? 'success' : 'danger'" disabled>
            {{ currentTask.status === 'PENDING' ? '待审批' : currentTask.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input v-model="currentTask.comment" type="textarea" disabled></el-input>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-input v-model="currentTask.createTime" disabled></el-input>
        </el-form-item>
        <el-form-item label="更新时间">
          <el-input v-model="currentTask.updateTime" disabled></el-input>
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
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const approvalTasks = ref([])
const currentTask = ref({})
const searchKeyword = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const approveDialogVisible = ref(false)
const viewDialogVisible = ref(false)
const approveFormRef = ref(null)
const approveForm = reactive({
  status: 'APPROVED',
  comment: ''
})
const approveRules = {
  status: [
    { required: true, message: '请选择审批结果', trigger: 'change' }
  ]
}

// 获取审批任务列表
const getApprovalTasks = async () => {
  try {
    const response = await axios.get('/approvals/tasks', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        status: statusFilter.value
      }
    })
    approvalTasks.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取审批任务列表失败:', error)
  }
}

// 搜索审批任务
const searchApprovalTasks = () => {
  currentPage.value = 1
  getApprovalTasks()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getApprovalTasks()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getApprovalTasks()
}

// 审批
const handleApprove = (task) => {
  currentTask.value = task
  Object.assign(approveForm, {
    status: 'APPROVED',
    comment: ''
  })
  approveDialogVisible.value = true
}

// 查看审批任务
const handleViewApprovalTask = (task) => {
  currentTask.value = task
  viewDialogVisible.value = true
}

// 提交审批
const handleSubmitApproval = async () => {
  try {
    await approveFormRef.value.validate()
    
    // 提交审批
    await axios.put(`/approvals/tasks/${currentTask.value.id}/approve`, {
      status: approveForm.status,
      comment: approveForm.comment
    })
    ElMessage.success('审批成功')
    
    approveDialogVisible.value = false
    getApprovalTasks()
  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批失败')
  }
}

onMounted(() => {
  getApprovalTasks()
})
</script>

<style scoped>
.approval-task-management-container {
  padding: 20px;
}

.search-filter-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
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

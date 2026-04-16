<template>
  <div class="approval-instance-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索审批实例名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchApprovalInstances">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddApprovalInstance">
        <el-icon><Plus /></el-icon>
        <span>发起审批</span>
      </el-button>
    </div>
    
    <!-- 审批实例列表 -->
    <el-table :data="approvalInstances" style="width: 100%">
      <el-table-column prop="id" label="审批实例ID" width="100"></el-table-column>
      <el-table-column prop="instanceName" label="审批实例名称" width="150"></el-table-column>
      <el-table-column prop="approvalFlow.flowName" label="审批流程" width="150"></el-table-column>
      <el-table-column prop="submitterId" label="提交人ID" width="100"></el-table-column>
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
          <el-button type="primary" size="small" @click="handleViewApprovalInstance(scope.row)">查看</el-button>
          <el-button type="danger" size="small" @click="handleDeleteApprovalInstance(scope.row.id)">删除</el-button>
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
    
    <!-- 发起审批对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="approvalInstanceForm" :rules="approvalInstanceRules" ref="approvalInstanceFormRef" label-width="100px">
        <el-form-item label="审批实例名称" prop="instanceName">
          <el-input v-model="approvalInstanceForm.instanceName"></el-input>
        </el-form-item>
        <el-form-item label="审批流程" prop="approvalFlowId">
          <el-select v-model="approvalInstanceForm.approvalFlowId" placeholder="请选择审批流程">
            <el-option v-for="flow in approvalFlows" :key="flow.id" :label="flow.flowName" :value="flow.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审批内容" prop="content">
          <el-input v-model="approvalInstanceForm.content" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看审批实例对话框 -->
    <el-dialog v-model="viewDialogVisible" title="审批实例详情" width="800px">
      <el-form :model="currentInstance" label-width="100px">
        <el-form-item label="审批实例名称">
          <el-input v-model="currentInstance.instanceName" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批流程">
          <el-input :value="currentInstance.approvalFlow?.flowName" disabled></el-input>
        </el-form-item>
        <el-form-item label="提交人ID">
          <el-input v-model="currentInstance.submitterId" disabled></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="currentInstance.status === 'PENDING' ? 'warning' : currentInstance.status === 'APPROVED' ? 'success' : 'danger'" disabled>
            {{ currentInstance.status === 'PENDING' ? '待审批' : currentInstance.status === 'APPROVED' ? '已通过' : '已拒绝' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="审批内容">
          <el-input v-model="currentInstance.content" type="textarea" disabled></el-input>
        </el-form-item>
        <el-form-item label="审批任务">
          <el-table :data="currentInstanceTasks" style="width: 100%">
            <el-table-column prop="id" label="任务ID" width="100"></el-table-column>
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
          </el-table>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const approvalInstances = ref([])
const approvalFlows = ref([])
const currentInstance = ref({})
const currentInstanceTasks = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogTitle = ref('发起审批')
const approvalInstanceFormRef = ref(null)
const approvalInstanceForm = reactive({
  id: null,
  instanceName: '',
  approvalFlowId: null,
  content: ''
})
const approvalInstanceRules = {
  instanceName: [
    { required: true, message: '请输入审批实例名称', trigger: 'blur' }
  ],
  approvalFlowId: [
    { required: true, message: '请选择审批流程', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入审批内容', trigger: 'blur' }
  ]
}

// 获取审批实例列表
const getApprovalInstances = async () => {
  try {
    const response = await axios.get('/approvals/instances', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    approvalInstances.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取审批实例列表失败:', error)
  }
}

// 获取审批流程列表
const getApprovalFlows = async () => {
  try {
    const response = await axios.get('/approvals/flows')
    approvalFlows.value = response.data
  } catch (error) {
    console.error('获取审批流程列表失败:', error)
  }
}

// 搜索审批实例
const searchApprovalInstances = () => {
  currentPage.value = 1
  getApprovalInstances()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getApprovalInstances()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getApprovalInstances()
}

// 发起审批
const handleAddApprovalInstance = () => {
  dialogTitle.value = '发起审批'
  Object.assign(approvalInstanceForm, {
    id: null,
    instanceName: '',
    approvalFlowId: null,
    content: ''
  })
  dialogVisible.value = true
}

// 查看审批实例
const handleViewApprovalInstance = async (instance) => {
  currentInstance.value = instance
  
  // 获取审批任务
  try {
    const response = await axios.get(`/approvals/instances/${instance.id}/tasks`)
    currentInstanceTasks.value = response.data
  } catch (error) {
    console.error('获取审批任务失败:', error)
  }
  
  viewDialogVisible.value = true
}

// 删除审批实例
const handleDeleteApprovalInstance = (id) => {
  ElMessageBox.confirm('确定要删除该审批实例吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/approvals/instances/${id}`)
      ElMessage.success('删除成功')
      getApprovalInstances()
    } catch (error) {
      console.error('删除审批实例失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await approvalInstanceFormRef.value.validate()
    
    // 发起审批
    await axios.post('/approvals/instances', approvalInstanceForm)
    ElMessage.success('发起审批成功')
    
    dialogVisible.value = false
    getApprovalInstances()
  } catch (error) {
    console.error('发起审批失败:', error)
    ElMessage.error('发起审批失败')
  }
}

onMounted(() => {
  getApprovalInstances()
  getApprovalFlows()
})
</script>

<style scoped>
.approval-instance-management-container {
  padding: 20px;
}

.search-add-container {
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

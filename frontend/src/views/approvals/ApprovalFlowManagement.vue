<template>
  <div class="approval-flow-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索审批流程名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchApprovalFlows">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddApprovalFlow">
        <el-icon><Plus /></el-icon>
        <span>添加审批流程</span>
      </el-button>
    </div>
    
    <!-- 审批流程列表 -->
    <el-table :data="approvalFlows" style="width: 100%">
      <el-table-column prop="id" label="审批流程ID" width="100"></el-table-column>
      <el-table-column prop="flowName" label="审批流程名称" width="150"></el-table-column>
      <el-table-column prop="flowCode" label="审批流程编码" width="150"></el-table-column>
      <el-table-column prop="approvalType.typeName" label="审批类型" width="150"></el-table-column>
      <el-table-column prop="description" label="审批流程描述"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditApprovalFlow(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteApprovalFlow(scope.row.id)">删除</el-button>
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
    
    <!-- 添加/编辑审批流程对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="approvalFlowForm" :rules="approvalFlowRules" ref="approvalFlowFormRef" label-width="100px">
        <el-form-item label="审批流程名称" prop="flowName">
          <el-input v-model="approvalFlowForm.flowName"></el-input>
        </el-form-item>
        <el-form-item label="审批流程编码" prop="flowCode">
          <el-input v-model="approvalFlowForm.flowCode"></el-input>
        </el-form-item>
        <el-form-item label="审批类型" prop="approvalTypeId">
          <el-select v-model="approvalFlowForm.approvalTypeId" placeholder="请选择审批类型">
            <el-option v-for="type in approvalTypes" :key="type.id" :label="type.typeName" :value="type.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="审批流程描述" prop="description">
          <el-input v-model="approvalFlowForm.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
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

const approvalFlows = ref([])
const approvalTypes = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加审批流程')
const approvalFlowFormRef = ref(null)
const approvalFlowForm = reactive({
  id: null,
  flowName: '',
  flowCode: '',
  approvalTypeId: null,
  description: ''
})
const approvalFlowRules = {
  flowName: [
    { required: true, message: '请输入审批流程名称', trigger: 'blur' }
  ],
  flowCode: [
    { required: true, message: '请输入审批流程编码', trigger: 'blur' }
  ],
  approvalTypeId: [
    { required: true, message: '请选择审批类型', trigger: 'blur' }
  ]
}

// 获取审批流程列表
const getApprovalFlows = async () => {
  try {
    const response = await axios.get('/approvals/flows', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    approvalFlows.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取审批流程列表失败:', error)
  }
}

// 获取审批类型列表
const getApprovalTypes = async () => {
  try {
    const response = await axios.get('/approvals/types')
    approvalTypes.value = response.data
  } catch (error) {
    console.error('获取审批类型列表失败:', error)
  }
}

// 搜索审批流程
const searchApprovalFlows = () => {
  currentPage.value = 1
  getApprovalFlows()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getApprovalFlows()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getApprovalFlows()
}

// 添加审批流程
const handleAddApprovalFlow = () => {
  dialogTitle.value = '添加审批流程'
  Object.assign(approvalFlowForm, {
    id: null,
    flowName: '',
    flowCode: '',
    approvalTypeId: null,
    description: ''
  })
  dialogVisible.value = true
}

// 编辑审批流程
const handleEditApprovalFlow = (approvalFlow) => {
  dialogTitle.value = '编辑审批流程'
  Object.assign(approvalFlowForm, approvalFlow)
  dialogVisible.value = true
}

// 删除审批流程
const handleDeleteApprovalFlow = (id) => {
  ElMessageBox.confirm('确定要删除该审批流程吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/approvals/flows/${id}`)
      ElMessage.success('删除成功')
      getApprovalFlows()
    } catch (error) {
      console.error('删除审批流程失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await approvalFlowFormRef.value.validate()
    
    if (approvalFlowForm.id) {
      // 更新审批流程
      await axios.put(`/approvals/flows/${approvalFlowForm.id}`, approvalFlowForm)
      ElMessage.success('更新成功')
    } else {
      // 添加审批流程
      await axios.post('/approvals/flows', approvalFlowForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getApprovalFlows()
  } catch (error) {
    console.error('保存审批流程失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getApprovalFlows()
  getApprovalTypes()
})
</script>

<style scoped>
.approval-flow-management-container {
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

<template>
  <div class="approval-node-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索审批节点名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchApprovalNodes">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddApprovalNode">
        <el-icon><Plus /></el-icon>
        <span>添加审批节点</span>
      </el-button>
    </div>
    
    <!-- 审批节点列表 -->
    <el-table :data="approvalNodes" style="width: 100%">
      <el-table-column prop="id" label="审批节点ID" width="100"></el-table-column>
      <el-table-column prop="nodeName" label="审批节点名称" width="150"></el-table-column>
      <el-table-column prop="nodeCode" label="审批节点编码" width="150"></el-table-column>
      <el-table-column prop="approvalFlow.flowName" label="所属审批流程" width="150"></el-table-column>
      <el-table-column prop="nodeType" label="节点类型" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.nodeType === 'START' ? 'primary' : scope.row.nodeType === 'APPROVAL' ? 'success' : 'warning'">
            {{ scope.row.nodeType === 'START' ? '开始' : scope.row.nodeType === 'APPROVAL' ? '审批' : '结束' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="order" label="节点顺序" width="100"></el-table-column>
      <el-table-column prop="description" label="审批节点描述"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditApprovalNode(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteApprovalNode(scope.row.id)">删除</el-button>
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
    
    <!-- 添加/编辑审批节点对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="approvalNodeForm" :rules="approvalNodeRules" ref="approvalNodeFormRef" label-width="100px">
        <el-form-item label="审批节点名称" prop="nodeName">
          <el-input v-model="approvalNodeForm.nodeName"></el-input>
        </el-form-item>
        <el-form-item label="审批节点编码" prop="nodeCode">
          <el-input v-model="approvalNodeForm.nodeCode"></el-input>
        </el-form-item>
        <el-form-item label="所属审批流程" prop="approvalFlowId">
          <el-select v-model="approvalNodeForm.approvalFlowId" placeholder="请选择审批流程">
            <el-option v-for="flow in approvalFlows" :key="flow.id" :label="flow.flowName" :value="flow.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="节点类型" prop="nodeType">
          <el-select v-model="approvalNodeForm.nodeType" placeholder="请选择节点类型">
            <el-option label="开始" value="START"></el-option>
            <el-option label="审批" value="APPROVAL"></el-option>
            <el-option label="结束" value="END"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="节点顺序" prop="order">
          <el-input v-model="approvalNodeForm.order" type="number"></el-input>
        </el-form-item>
        <el-form-item label="审批节点描述" prop="description">
          <el-input v-model="approvalNodeForm.description" type="textarea"></el-input>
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

const approvalNodes = ref([])
const approvalFlows = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加审批节点')
const approvalNodeFormRef = ref(null)
const approvalNodeForm = reactive({
  id: null,
  nodeName: '',
  nodeCode: '',
  approvalFlowId: null,
  nodeType: 'APPROVAL',
  order: 0,
  description: ''
})
const approvalNodeRules = {
  nodeName: [
    { required: true, message: '请输入审批节点名称', trigger: 'blur' }
  ],
  nodeCode: [
    { required: true, message: '请输入审批节点编码', trigger: 'blur' }
  ],
  approvalFlowId: [
    { required: true, message: '请选择所属审批流程', trigger: 'blur' }
  ],
  nodeType: [
    { required: true, message: '请选择节点类型', trigger: 'blur' }
  ],
  order: [
    { required: true, message: '请输入节点顺序', trigger: 'blur' }
  ]
}

// 获取审批节点列表
const getApprovalNodes = async () => {
  try {
    const response = await axios.get('/approvals/nodes', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    approvalNodes.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取审批节点列表失败:', error)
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

// 搜索审批节点
const searchApprovalNodes = () => {
  currentPage.value = 1
  getApprovalNodes()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getApprovalNodes()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getApprovalNodes()
}

// 添加审批节点
const handleAddApprovalNode = () => {
  dialogTitle.value = '添加审批节点'
  Object.assign(approvalNodeForm, {
    id: null,
    nodeName: '',
    nodeCode: '',
    approvalFlowId: null,
    nodeType: 'APPROVAL',
    order: 0,
    description: ''
  })
  dialogVisible.value = true
}

// 编辑审批节点
const handleEditApprovalNode = (approvalNode) => {
  dialogTitle.value = '编辑审批节点'
  Object.assign(approvalNodeForm, approvalNode)
  dialogVisible.value = true
}

// 删除审批节点
const handleDeleteApprovalNode = (id) => {
  ElMessageBox.confirm('确定要删除该审批节点吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/approvals/nodes/${id}`)
      ElMessage.success('删除成功')
      getApprovalNodes()
    } catch (error) {
      console.error('删除审批节点失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await approvalNodeFormRef.value.validate()
    
    if (approvalNodeForm.id) {
      // 更新审批节点
      await axios.put(`/approvals/nodes/${approvalNodeForm.id}`, approvalNodeForm)
      ElMessage.success('更新成功')
    } else {
      // 添加审批节点
      await axios.post('/approvals/nodes', approvalNodeForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getApprovalNodes()
  } catch (error) {
    console.error('保存审批节点失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getApprovalNodes()
  getApprovalFlows()
})
</script>

<style scoped>
.approval-node-management-container {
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

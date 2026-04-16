<template>
  <div class="approval-type-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索审批类型名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchApprovalTypes">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddApprovalType">
        <el-icon><Plus /></el-icon>
        <span>添加审批类型</span>
      </el-button>
    </div>
    
    <!-- 审批类型列表 -->
    <el-table :data="approvalTypes" style="width: 100%">
      <el-table-column prop="id" label="审批类型ID" width="100"></el-table-column>
      <el-table-column prop="typeName" label="审批类型名称" width="150"></el-table-column>
      <el-table-column prop="typeCode" label="审批类型编码" width="150"></el-table-column>
      <el-table-column prop="description" label="审批类型描述"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditApprovalType(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteApprovalType(scope.row.id)">删除</el-button>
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
    
    <!-- 添加/编辑审批类型对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="approvalTypeForm" :rules="approvalTypeRules" ref="approvalTypeFormRef" label-width="100px">
        <el-form-item label="审批类型名称" prop="typeName">
          <el-input v-model="approvalTypeForm.typeName"></el-input>
        </el-form-item>
        <el-form-item label="审批类型编码" prop="typeCode">
          <el-input v-model="approvalTypeForm.typeCode"></el-input>
        </el-form-item>
        <el-form-item label="审批类型描述" prop="description">
          <el-input v-model="approvalTypeForm.description" type="textarea"></el-input>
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

const approvalTypes = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加审批类型')
const approvalTypeFormRef = ref(null)
const approvalTypeForm = reactive({
  id: null,
  typeName: '',
  typeCode: '',
  description: ''
})
const approvalTypeRules = {
  typeName: [
    { required: true, message: '请输入审批类型名称', trigger: 'blur' }
  ],
  typeCode: [
    { required: true, message: '请输入审批类型编码', trigger: 'blur' }
  ]
}

// 获取审批类型列表
const getApprovalTypes = async () => {
  try {
    const response = await axios.get('/approvals/types', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    approvalTypes.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取审批类型列表失败:', error)
  }
}

// 搜索审批类型
const searchApprovalTypes = () => {
  currentPage.value = 1
  getApprovalTypes()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getApprovalTypes()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getApprovalTypes()
}

// 添加审批类型
const handleAddApprovalType = () => {
  dialogTitle.value = '添加审批类型'
  Object.assign(approvalTypeForm, {
    id: null,
    typeName: '',
    typeCode: '',
    description: ''
  })
  dialogVisible.value = true
}

// 编辑审批类型
const handleEditApprovalType = (approvalType) => {
  dialogTitle.value = '编辑审批类型'
  Object.assign(approvalTypeForm, approvalType)
  dialogVisible.value = true
}

// 删除审批类型
const handleDeleteApprovalType = (id) => {
  ElMessageBox.confirm('确定要删除该审批类型吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/approvals/types/${id}`)
      ElMessage.success('删除成功')
      getApprovalTypes()
    } catch (error) {
      console.error('删除审批类型失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await approvalTypeFormRef.value.validate()
    
    if (approvalTypeForm.id) {
      // 更新审批类型
      await axios.put(`/approvals/types/${approvalTypeForm.id}`, approvalTypeForm)
      ElMessage.success('更新成功')
    } else {
      // 添加审批类型
      await axios.post('/approvals/types', approvalTypeForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getApprovalTypes()
  } catch (error) {
    console.error('保存审批类型失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getApprovalTypes()
})
</script>

<style scoped>
.approval-type-management-container {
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

<template>
  <div class="document-permission-management-container">
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索文档权限" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchDocumentPermissions">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddDocumentPermission">
        <el-icon><Plus /></el-icon>
        <span>添加文档权限</span>
      </el-button>
    </div>
    
    <!-- 文档权限列表 -->
    <el-table :data="documentPermissions" style="width: 100%">
      <el-table-column prop="id" label="权限ID" width="100"></el-table-column>
      <el-table-column prop="document.documentName" label="文档名称" width="200"></el-table-column>
      <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
      <el-table-column prop="userName" label="用户姓名" width="120"></el-table-column>
      <el-table-column prop="permissionType" label="权限类型" width="120">
        <template #default="scope">
          <el-tag>{{ scope.row.permissionType === 'READ' ? '只读' : '读写' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditDocumentPermission(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteDocumentPermission(scope.row.id)">删除</el-button>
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
    
    <!-- 添加/编辑文档权限对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="documentPermissionForm" :rules="documentPermissionRules" ref="documentPermissionFormRef" label-width="100px">
        <el-form-item label="文档" prop="documentId">
          <el-select v-model="documentPermissionForm.documentId" placeholder="请选择文档">
            <el-option v-for="doc in documents" :key="doc.id" :label="doc.documentName" :value="doc.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="documentPermissionForm.userId"></el-input>
        </el-form-item>
        <el-form-item label="用户姓名" prop="userName">
          <el-input v-model="documentPermissionForm.userName"></el-input>
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-select v-model="documentPermissionForm.permissionType" placeholder="请选择权限类型">
            <el-option label="只读" value="READ"></el-option>
            <el-option label="读写" value="WRITE"></el-option>
          </el-select>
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

const documentPermissions = ref([])
const documents = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加文档权限')
const documentPermissionFormRef = ref(null)
const documentPermissionForm = reactive({
  id: null,
  documentId: null,
  userId: '',
  userName: '',
  permissionType: 'READ'
})
const documentPermissionRules = {
  documentId: [
    { required: true, message: '请选择文档', trigger: 'blur' }
  ],
  userId: [
    { required: true, message: '请输入用户ID', trigger: 'blur' }
  ],
  userName: [
    { required: true, message: '请输入用户姓名', trigger: 'blur' }
  ],
  permissionType: [
    { required: true, message: '请选择权限类型', trigger: 'blur' }
  ]
}

// 获取文档权限列表
const getDocumentPermissions = async () => {
  try {
    const response = await axios.get('/documents/permissions', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    documentPermissions.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取文档权限列表失败:', error)
  }
}

// 获取文档列表
const getDocuments = async () => {
  try {
    const response = await axios.get('/documents')
    documents.value = response.data
  } catch (error) {
    console.error('获取文档列表失败:', error)
  }
}

// 搜索文档权限
const searchDocumentPermissions = () => {
  currentPage.value = 1
  getDocumentPermissions()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getDocumentPermissions()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getDocumentPermissions()
}

// 添加文档权限
const handleAddDocumentPermission = () => {
  dialogTitle.value = '添加文档权限'
  Object.assign(documentPermissionForm, {
    id: null,
    documentId: null,
    userId: '',
    userName: '',
    permissionType: 'READ'
  })
  dialogVisible.value = true
}

// 编辑文档权限
const handleEditDocumentPermission = (permission) => {
  dialogTitle.value = '编辑文档权限'
  Object.assign(documentPermissionForm, permission)
  dialogVisible.value = true
}

// 删除文档权限
const handleDeleteDocumentPermission = (id) => {
  ElMessageBox.confirm('确定要删除该文档权限吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/documents/permissions/${id}`)
      ElMessage.success('删除成功')
      getDocumentPermissions()
    } catch (error) {
      console.error('删除文档权限失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await documentPermissionFormRef.value.validate()
    
    if (documentPermissionForm.id) {
      // 更新文档权限
      await axios.put(`/documents/permissions/${documentPermissionForm.id}`, documentPermissionForm)
      ElMessage.success('更新成功')
    } else {
      // 添加文档权限
      await axios.post('/documents/permissions', documentPermissionForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getDocumentPermissions()
  } catch (error) {
    console.error('保存文档权限失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getDocumentPermissions()
  getDocuments()
})
</script>

<style scoped>
.document-permission-management-container {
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

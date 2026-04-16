<template>
  <div class="permission-management-container">
    <h2>权限管理</h2>
    
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索权限名称或编码" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchPermissions">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddPermission">
        <el-icon><Plus /></el-icon>
        <span>添加权限</span>
      </el-button>
    </div>
    
    <!-- 权限列表 -->
    <el-table :data="permissions" style="width: 100%">
      <el-table-column prop="id" label="权限ID" width="80"></el-table-column>
      <el-table-column prop="permissionName" label="权限名称" width="150"></el-table-column>
      <el-table-column prop="permissionCode" label="权限编码" width="150"></el-table-column>
      <el-table-column prop="moduleName" label="模块名称" width="150"></el-table-column>
      <el-table-column prop="description" label="权限描述"></el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditPermission(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeletePermission(scope.row.id)">删除</el-button>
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
    
    <!-- 添加/编辑权限对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="permissionForm" :rules="permissionRules" ref="permissionFormRef" label-width="100px">
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="permissionForm.permissionName"></el-input>
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input v-model="permissionForm.permissionCode"></el-input>
        </el-form-item>
        <el-form-item label="模块名称" prop="moduleName">
          <el-input v-model="permissionForm.moduleName"></el-input>
        </el-form-item>
        <el-form-item label="权限描述" prop="description">
          <el-input v-model="permissionForm.description" type="textarea"></el-input>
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
import axios from 'axios'

const permissions = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加权限')
const permissionFormRef = ref(null)
const permissionForm = reactive({
  id: null,
  permissionName: '',
  permissionCode: '',
  moduleName: '',
  description: ''
})
const permissionRules = {
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限编码', trigger: 'blur' }
  ],
  moduleName: [
    { required: true, message: '请输入模块名称', trigger: 'blur' }
  ]
}

// 获取权限列表
const getPermissions = async () => {
  try {
    const response = await axios.get('/sys/permissions', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    permissions.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取权限列表失败:', error)
  }
}

// 搜索权限
const searchPermissions = () => {
  currentPage.value = 1
  getPermissions()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getPermissions()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getPermissions()
}

// 添加权限
const handleAddPermission = () => {
  dialogTitle.value = '添加权限'
  Object.assign(permissionForm, {
    id: null,
    permissionName: '',
    permissionCode: '',
    moduleName: '',
    description: ''
  })
  dialogVisible.value = true
}

// 编辑权限
const handleEditPermission = (permission) => {
  dialogTitle.value = '编辑权限'
  Object.assign(permissionForm, permission)
  dialogVisible.value = true
}

// 删除权限
const handleDeletePermission = (id) => {
  ElMessageBox.confirm('确定要删除该权限吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/sys/permissions/${id}`)
      ElMessage.success('删除成功')
      getPermissions()
    } catch (error) {
      console.error('删除权限失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await permissionFormRef.value.validate()
    
    if (permissionForm.id) {
      // 更新权限
      await axios.put(`/sys/permissions/${permissionForm.id}`, permissionForm)
      ElMessage.success('更新成功')
    } else {
      // 添加权限
      await axios.post('/sys/permissions', permissionForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getPermissions()
  } catch (error) {
    console.error('保存权限失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getPermissions()
})
</script>

<style scoped>
.permission-management-container {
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

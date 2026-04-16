<template>
  <div class="role-management-container">
    <h2>角色管理</h2>
    
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索角色名称或编码" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchRoles">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddRole">
        <el-icon><Plus /></el-icon>
        <span>添加角色</span>
      </el-button>
    </div>
    
    <!-- 角色列表 -->
    <el-table :data="roles" style="width: 100%">
      <el-table-column prop="id" label="角色ID" width="80"></el-table-column>
      <el-table-column prop="roleName" label="角色名称" width="150"></el-table-column>
      <el-table-column prop="roleCode" label="角色编码" width="150"></el-table-column>
      <el-table-column prop="description" label="角色描述"></el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditRole(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteRole(scope.row.id)">删除</el-button>
          <el-button type="info" size="small" @click="handleAssignPermissions(scope.row.id)">分配权限</el-button>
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
    
    <!-- 添加/编辑角色对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="roleForm" :rules="roleRules" ref="roleFormRef" label-width="100px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleForm.roleName"></el-input>
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="roleForm.roleCode"></el-input>
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input v-model="roleForm.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 分配权限对话框 -->
    <el-dialog v-model="permissionDialogVisible" title="分配权限">
      <el-form>
        <el-form-item label="角色ID">
          <el-input v-model="currentRoleId" disabled></el-input>
        </el-form-item>
        <el-form-item label="权限">
          <el-checkbox-group v-model="selectedPermissions">
            <el-checkbox v-for="permission in permissions" :key="permission.id" :label="permission.id">
              {{ permission.permissionName }} ({{ permission.moduleName }})
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="permissionDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAssignPermissionsSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const roles = ref([])
const permissions = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const permissionDialogVisible = ref(false)
const dialogTitle = ref('添加角色')
const roleFormRef = ref(null)
const roleForm = reactive({
  id: null,
  roleName: '',
  roleCode: '',
  description: ''
})
const roleRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ],
  roleCode: [
    { required: true, message: '请输入角色编码', trigger: 'blur' }
  ]
}

// 分配权限相关
const currentRoleId = ref('')
const selectedPermissions = ref([])

// 获取角色列表
const getRoles = async () => {
  try {
    const response = await axios.get('/sys/roles', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    roles.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取角色列表失败:', error)
  }
}

// 搜索角色
const searchRoles = () => {
  currentPage.value = 1
  getRoles()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getRoles()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getRoles()
}

// 添加角色
const handleAddRole = () => {
  dialogTitle.value = '添加角色'
  Object.assign(roleForm, {
    id: null,
    roleName: '',
    roleCode: '',
    description: ''
  })
  dialogVisible.value = true
}

// 编辑角色
const handleEditRole = (role) => {
  dialogTitle.value = '编辑角色'
  Object.assign(roleForm, role)
  dialogVisible.value = true
}

// 删除角色
const handleDeleteRole = (id) => {
  ElMessageBox.confirm('确定要删除该角色吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/sys/roles/${id}`)
      ElMessage.success('删除成功')
      getRoles()
    } catch (error) {
      console.error('删除角色失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 分配权限
const handleAssignPermissions = async (roleId) => {
  currentRoleId.value = roleId
  selectedPermissions.value = []
  
  // 获取权限列表
  try {
    const permissionsResponse = await axios.get('/sys/permissions')
    permissions.value = permissionsResponse.data
    
    // 获取角色当前权限
    const rolePermissionsResponse = await axios.get(`/sys/roles/${roleId}/permissions`)
    const rolePermissions = rolePermissionsResponse.data
    selectedPermissions.value = rolePermissions.map(permission => permission.id)
    
    permissionDialogVisible.value = true
  } catch (error) {
    console.error('获取权限列表失败:', error)
  }
}

// 提交分配权限
const handleAssignPermissionsSubmit = async () => {
  try {
    await axios.put(`/sys/roles/${currentRoleId.value}/permissions`, selectedPermissions.value)
    ElMessage.success('权限分配成功')
    permissionDialogVisible.value = false
  } catch (error) {
    console.error('分配权限失败:', error)
    ElMessage.error('分配失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await roleFormRef.value.validate()
    
    if (roleForm.id) {
      // 更新角色
      await axios.put(`/sys/roles/${roleForm.id}`, roleForm)
      ElMessage.success('更新成功')
    } else {
      // 添加角色
      await axios.post('/sys/roles', roleForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getRoles()
  } catch (error) {
    console.error('保存角色失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getRoles()
})
</script>

<style scoped>
.role-management-container {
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

<template>
  <div class="user-management-container">
    <h2>用户管理</h2>
    
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索用户名或昵称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchUsers">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddUser">
        <el-icon><Plus /></el-icon>
        <span>添加用户</span>
      </el-button>
    </div>
    
    <!-- 用户列表 -->
    <el-table :data="users" style="width: 100%">
      <el-table-column prop="id" label="用户ID" width="80"></el-table-column>
      <el-table-column prop="username" label="用户名" width="150"></el-table-column>
      <el-table-column prop="nickname" label="昵称" width="150"></el-table-column>
      <el-table-column prop="email" label="邮箱"></el-table-column>
      <el-table-column prop="phone" label="手机号" width="150"></el-table-column>
      <el-table-column prop="departmentId" label="部门ID" width="100"></el-table-column>
      <el-table-column prop="enabled" label="状态" width="100">
        <template #default="scope">
          <el-switch v-model="scope.row.enabled" @change="handleToggleUserStatus(scope.row.id, scope.row.enabled)"></el-switch>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditUser(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDeleteUser(scope.row.id)">删除</el-button>
          <el-button type="info" size="small" @click="handleAssignRoles(scope.row.id)">分配角色</el-button>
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
    
    <!-- 添加/编辑用户对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username"></el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email"></el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone"></el-input>
        </el-form-item>
        <el-form-item label="部门ID" prop="departmentId">
          <el-input v-model="userForm.departmentId" type="number"></el-input>
        </el-form-item>
        <el-form-item label="密码" v-if="!userForm.id">
          <el-input v-model="userForm.password" type="password"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 分配角色对话框 -->
    <el-dialog v-model="roleDialogVisible" title="分配角色">
      <el-form>
        <el-form-item label="用户ID">
          <el-input v-model="currentUserId" disabled></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="selectedRoles">
            <el-checkbox v-for="role in roles" :key="role.id" :label="role.id">
              {{ role.roleName }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="roleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleAssignRolesSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import axios from 'axios'

const users = ref([])
const roles = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const roleDialogVisible = ref(false)
const dialogTitle = ref('添加用户')
const userFormRef = ref(null)
const userForm = reactive({
  id: null,
  username: '',
  nickname: '',
  email: '',
  phone: '',
  departmentId: null,
  password: ''
})
const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' }
  ],
  departmentId: [
    { required: true, message: '请输入部门ID', trigger: 'blur' }
  ]
}

// 分配角色相关
const currentUserId = ref('')
const selectedRoles = ref([])

// 获取用户列表
const getUsers = async () => {
  try {
    const response = await axios.get('/sys/users', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchKeyword.value
      }
    })
    users.value = response.data
    total.value = response.headers['x-total-count'] || response.data.length
  } catch (error) {
    console.error('获取用户列表失败:', error)
  }
}

// 搜索用户
const searchUsers = () => {
  currentPage.value = 1
  getUsers()
}

// 分页处理
const handleSizeChange = (size) => {
  pageSize.value = size
  getUsers()
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  getUsers()
}

// 添加用户
const handleAddUser = () => {
  dialogTitle.value = '添加用户'
  Object.assign(userForm, {
    id: null,
    username: '',
    nickname: '',
    email: '',
    phone: '',
    departmentId: null,
    password: ''
  })
  dialogVisible.value = true
}

// 编辑用户
const handleEditUser = (user) => {
  dialogTitle.value = '编辑用户'
  Object.assign(userForm, user)
  dialogVisible.value = true
}

// 删除用户
const handleDeleteUser = (id) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/sys/users/${id}`)
      ElMessage.success('删除成功')
      getUsers()
    } catch (error) {
      console.error('删除用户失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 启用/禁用用户
const handleToggleUserStatus = async (id, enabled) => {
  try {
    await axios.put(`/sys/users/${id}/status`, { enabled })
    ElMessage.success('状态更新成功')
  } catch (error) {
    console.error('更新用户状态失败:', error)
    ElMessage.error('更新失败')
    // 恢复原来的状态
    const user = users.value.find(u => u.id === id)
    if (user) {
      user.enabled = !enabled
    }
  }
}

// 分配角色
const handleAssignRoles = async (userId) => {
  currentUserId.value = userId
  selectedRoles.value = []
  
  // 获取角色列表
  try {
    const rolesResponse = await axios.get('/sys/roles')
    roles.value = rolesResponse.data
    
    // 获取用户当前角色
    const userRolesResponse = await axios.get(`/sys/users/${userId}/roles`)
    const userRoles = userRolesResponse.data
    selectedRoles.value = userRoles.map(role => role.id)
    
    roleDialogVisible.value = true
  } catch (error) {
    console.error('获取角色列表失败:', error)
  }
}

// 提交分配角色
const handleAssignRolesSubmit = async () => {
  try {
    await axios.put(`/sys/users/${currentUserId.value}/roles`, selectedRoles.value)
    ElMessage.success('角色分配成功')
    roleDialogVisible.value = false
  } catch (error) {
    console.error('分配角色失败:', error)
    ElMessage.error('分配失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await userFormRef.value.validate()
    
    if (userForm.id) {
      // 更新用户
      await axios.put(`/sys/users/${userForm.id}`, userForm)
      ElMessage.success('更新成功')
    } else {
      // 添加用户
      await axios.post('/sys/users', userForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getUsers()
  } catch (error) {
    console.error('保存用户失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getUsers()
})
</script>

<style scoped>
.user-management-container {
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

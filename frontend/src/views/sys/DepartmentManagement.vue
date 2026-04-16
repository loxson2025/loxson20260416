<template>
  <div class="department-management-container">
    <h2>部门管理</h2>
    
    <!-- 搜索和添加按钮 -->
    <div class="search-add-container">
      <el-input v-model="searchKeyword" placeholder="搜索部门名称" style="width: 300px; margin-right: 10px">
        <template #append>
          <el-button @click="searchDepartments">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="handleAddDepartment">
        <el-icon><Plus /></el-icon>
        <span>添加部门</span>
      </el-button>
    </div>
    
    <!-- 部门树 -->
    <el-card class="department-tree-card">
      <template #header>
        <div class="card-header">
          <span>部门树</span>
        </div>
      </template>
      <el-tree
        :data="departmentTree"
        :props="defaultProps"
        node-key="id"
        @node-click="handleNodeClick"
        style="margin-bottom: 20px"
      >
        <template #default="{ node, data }">
          <span class="custom-tree-node">
            <span>{{ data.departmentName }}</span>
            <span>
              <el-button type="primary" size="small" @click.stop="handleEditDepartment(data)">编辑</el-button>
              <el-button type="danger" size="small" @click.stop="handleDeleteDepartment(data.id)">删除</el-button>
            </span>
          </span>
        </template>
      </el-tree>
    </el-card>
    
    <!-- 部门列表 -->
    <el-card class="department-list-card">
      <template #header>
        <div class="card-header">
          <span>部门列表</span>
        </div>
      </template>
      <el-table :data="departments" style="width: 100%">
        <el-table-column prop="id" label="部门ID" width="80"></el-table-column>
        <el-table-column prop="departmentName" label="部门名称" width="150"></el-table-column>
        <el-table-column prop="parentId" label="父部门ID" width="100"></el-table-column>
        <el-table-column prop="level" label="部门级别" width="100"></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEditDepartment(scope.row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDeleteDepartment(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加/编辑部门对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="departmentForm" :rules="departmentRules" ref="departmentFormRef" label-width="100px">
        <el-form-item label="部门名称" prop="departmentName">
          <el-input v-model="departmentForm.departmentName"></el-input>
        </el-form-item>
        <el-form-item label="父部门ID" prop="parentId">
          <el-input v-model="departmentForm.parentId" type="number"></el-input>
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

const departments = ref([])
const departmentTree = ref([])
const searchKeyword = ref('')

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('添加部门')
const departmentFormRef = ref(null)
const departmentForm = reactive({
  id: null,
  departmentName: '',
  parentId: null
})
const departmentRules = {
  departmentName: [
    { required: true, message: '请输入部门名称', trigger: 'blur' }
  ]
}

// 部门树配置
const defaultProps = {
  children: 'children',
  label: 'departmentName'
}

// 获取部门列表
const getDepartments = async () => {
  try {
    const response = await axios.get('/sys/departments', {
      params: {
        keyword: searchKeyword.value
      }
    })
    departments.value = response.data
  } catch (error) {
    console.error('获取部门列表失败:', error)
  }
}

// 获取部门树
const getDepartmentTree = async () => {
  try {
    const response = await axios.get('/sys/departments/tree')
    departmentTree.value = response.data
  } catch (error) {
    console.error('获取部门树失败:', error)
  }
}

// 搜索部门
const searchDepartments = () => {
  getDepartments()
}

// 节点点击
const handleNodeClick = (data) => {
  console.log('点击了节点:', data)
}

// 添加部门
const handleAddDepartment = () => {
  dialogTitle.value = '添加部门'
  Object.assign(departmentForm, {
    id: null,
    departmentName: '',
    parentId: null
  })
  dialogVisible.value = true
}

// 编辑部门
const handleEditDepartment = (department) => {
  dialogTitle.value = '编辑部门'
  Object.assign(departmentForm, department)
  dialogVisible.value = true
}

// 删除部门
const handleDeleteDepartment = (id) => {
  ElMessageBox.confirm('确定要删除该部门吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await axios.delete(`/sys/departments/${id}`)
      ElMessage.success('删除成功')
      getDepartments()
      getDepartmentTree()
    } catch (error) {
      console.error('删除部门失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await departmentFormRef.value.validate()
    
    if (departmentForm.id) {
      // 更新部门
      await axios.put(`/sys/departments/${departmentForm.id}`, departmentForm)
      ElMessage.success('更新成功')
    } else {
      // 添加部门
      await axios.post('/sys/departments', departmentForm)
      ElMessage.success('添加成功')
    }
    
    dialogVisible.value = false
    getDepartments()
    getDepartmentTree()
  } catch (error) {
    console.error('保存部门失败:', error)
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getDepartments()
  getDepartmentTree()
})
</script>

<style scoped>
.department-management-container {
  padding: 20px;
}

.search-add-container {
  display: flex;
  margin-bottom: 20px;
  align-items: center;
}

.department-tree-card,
.department-list-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.custom-tree-node {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>

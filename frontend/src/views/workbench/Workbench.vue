<template>
  <div class="workbench-container">
    <h2>工作台</h2>
    
    <!-- 快捷入口 -->
    <el-card class="quick-entry-card">
      <template #header>
        <div class="card-header">
          <span>快捷入口</span>
        </div>
      </template>
      <div class="quick-entry-list">
        <el-button type="primary" @click="navigateTo('/approvals')">
          <el-icon><Document /></el-icon>
          <span>审批流程</span>
        </el-button>
        <el-button type="success" @click="navigateTo('/attendance-records')">
          <el-icon><Timer /></el-icon>
          <span>考勤管理</span>
        </el-button>
        <el-button type="info" @click="navigateTo('/documents')">
          <el-icon><Folder /></el-icon>
          <span>文档管理</span>
        </el-button>
        <el-button type="warning" @click="navigateTo('/sys/users')">
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </el-button>
      </div>
    </el-card>
    
    <!-- 待办事项 -->
    <el-card class="todo-card">
      <template #header>
        <div class="card-header">
          <span>待办事项</span>
          <el-button type="text" @click="refreshTodos">刷新</el-button>
        </div>
      </template>
      <el-table :data="todos" style="width: 100%">
        <el-table-column prop="title" label="标题" width="300"></el-table-column>
        <el-table-column prop="description" label="描述"></el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : 'success'">
              {{ scope.row.status === 'PENDING' ? '待处理' : '已完成' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 通知 -->
    <el-card class="notification-card">
      <template #header>
        <div class="card-header">
          <span>通知</span>
          <el-button type="text" @click="refreshNotifications">刷新</el-button>
        </div>
      </template>
      <el-table :data="notifications" style="width: 100%">
        <el-table-column prop="title" label="标题" width="300"></el-table-column>
        <el-table-column prop="content" label="内容"></el-table-column>
        <el-table-column prop="createTime" label="创建时间"></el-table-column>
        <el-table-column prop="read" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.read ? 'success' : 'info'">
              {{ scope.row.read ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Timer, Folder, Setting } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const todos = ref([])
const notifications = ref([])

const navigateTo = (path) => {
  router.push(path)
}

const refreshTodos = async () => {
  try {
    const response = await axios.get('/workbench/todos')
    todos.value = response.data
  } catch (error) {
    console.error('获取待办事项失败:', error)
  }
}

const refreshNotifications = async () => {
  try {
    const response = await axios.get('/workbench/notifications')
    notifications.value = response.data
  } catch (error) {
    console.error('获取通知失败:', error)
  }
}

onMounted(() => {
  refreshTodos()
  refreshNotifications()
})
</script>

<style scoped>
.workbench-container {
  padding: 20px;
}

.quick-entry-card {
  margin-bottom: 20px;
}

.quick-entry-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.todo-card,
.notification-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>

<template>
  <div class="home-container">
    <el-container style="height: 100vh;">
      <!-- 顶部导航栏 -->
      <el-header height="60px" class="header">
        <div class="header-left">
          <h1>OA办公系统</h1>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              {{ username }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 左侧菜单 -->
      <el-container>
        <el-aside width="200px" class="sidebar">
          <el-menu
            :default-active="activeMenu"
            class="el-menu-vertical-demo"
            @select="handleMenuSelect"
          >
            <el-menu-item index="/">
              <el-icon><HomeFilled /></el-icon>
              <span>工作台</span>
            </el-menu-item>
            <el-sub-menu index="sys">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>系统管理</span>
              </template>
              <el-menu-item index="/sys/users">用户管理</el-menu-item>
              <el-menu-item index="/sys/roles">角色管理</el-menu-item>
              <el-menu-item index="/sys/permissions">权限管理</el-menu-item>
              <el-menu-item index="/sys/departments">部门管理</el-menu-item>
            </el-sub-menu>
            <el-menu-item index="/approvals">
              <el-icon><Document /></el-icon>
              <span>审批流程</span>
            </el-menu-item>
            <el-menu-item index="/attendance-records">
              <el-icon><Timer /></el-icon>
              <span>考勤管理</span>
            </el-menu-item>
            <el-menu-item index="/documents">
              <el-icon><Folder /></el-icon>
              <span>文档管理</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        
        <!-- 主内容区 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { HomeFilled, Setting, Document, Timer, Folder, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const activeMenu = ref('/')
const username = ref('管理员')

const handleMenuSelect = (key) => {
  router.push(key)
  activeMenu.value = key
}

const handleLogout = () => {
  // 清除令牌
  localStorage.removeItem('token')
  localStorage.removeItem('refreshToken')
  // 跳转到登录页
  router.push('/login')
}

onMounted(() => {
  // 初始化默认菜单
  activeMenu.value = route.path
})
</script>

<style scoped>
.home-container {
  height: 100vh;
  overflow: hidden;
}

.header {
  background-color: #409eff;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left h1 {
  margin: 0;
  font-size: 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.sidebar {
  background-color: #f0f2f5;
  border-right: 1px solid #e4e7ed;
}

.main-content {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}
</style>

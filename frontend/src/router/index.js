import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/sys/users',
    name: 'UserManagement',
    component: () => import('../views/sys/UserManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/sys/roles',
    name: 'RoleManagement',
    component: () => import('../views/sys/RoleManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/sys/permissions',
    name: 'PermissionManagement',
    component: () => import('../views/sys/PermissionManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/sys/departments',
    name: 'DepartmentManagement',
    component: () => import('../views/sys/DepartmentManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/approvals',
    name: 'ApprovalManagement',
    component: () => import('../views/approvals/ApprovalManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/attendance-records',
    name: 'AttendanceManagement',
    component: () => import('../views/attendance/AttendanceManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/documents',
    name: 'DocumentManagement',
    component: () => import('../views/documents/DocumentManagement.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/workbench',
    name: 'Workbench',
    component: () => import('../views/workbench/Workbench.vue'),
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const token = localStorage.getItem('token')
  
  if (requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router

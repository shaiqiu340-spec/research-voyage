import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/storage'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, role: 'ADMIN' },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'pending-approvals',
        name: 'PendingApprovals',
        component: () => import('@/views/admin/PendingApprovals.vue'),
        meta: { title: '待审批', icon: 'Document' }
      },
      {
        path: 'user-manage',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'project-manage',
        name: 'ProjectManage',
        component: () => import('@/views/admin/ProjectManage.vue'),
        meta: { title: '项目管理', icon: 'Folder' }
      },
      {
        path: 'expense-approve',
        name: 'ExpenseApprove',
        component: () => import('@/views/admin/ExpenseApprove.vue'),
        meta: { title: '经费审批', icon: 'Wallet' }
      },
      {
        path: 'achievement-review',
        name: 'AchievementReview',
        component: () => import('@/views/admin/AchievementReview.vue'),
        meta: { title: '成果审核', icon: 'Trophy' }
      },
      {
        path: 'system-settings',
        name: 'SystemSettings',
        component: () => import('@/views/admin/SystemSettings.vue'),
        meta: { title: '系统设置', icon: 'Setting' }
      }
    ]
  },
  {
    path: '/teacher',
    component: () => import('@/layouts/TeacherLayout.vue'),
    redirect: '/teacher/dashboard',
    meta: { requiresAuth: true, role: 'TEACHER' },
    children: [
      {
        path: 'dashboard',
        name: 'TeacherDashboard',
        component: () => import('@/views/teacher/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'my-projects',
        name: 'MyProjects',
        component: () => import('@/views/teacher/MyProjects.vue'),
        meta: { title: '我的项目', icon: 'Folder' }
      },
      {
        path: 'research-process',
        name: 'ResearchProcess',
        component: () => import('@/views/teacher/ResearchProcess.vue'),
        meta: { title: '科研过程', icon: 'Notebook' }
      },
      {
        path: 'student-manage',
        name: 'StudentManage',
        component: () => import('@/views/teacher/StudentManage.vue'),
        meta: { title: '学生管理', icon: 'User' }
      },
      {
        path: 'my-finance',
        name: 'MyFinance',
        component: () => import('@/views/teacher/MyFinance.vue'),
        meta: { title: '我的经费', icon: 'Wallet' }
      },
      {
        path: 'my-achievements',
        name: 'MyAchievements',
        component: () => import('@/views/teacher/MyAchievements.vue'),
        meta: { title: '我的成果', icon: 'Trophy' }
      },
      {
        path: 'achievement-bulletin',
        name: 'AchievementBulletin',
        component: () => import('@/views/teacher/AchievementBulletin.vue'),
        meta: { title: '成果公告', icon: 'DataBoard' }
      },
      {
        path: 'my-applications',
        name: 'MyApplications',
        component: () => import('@/views/teacher/MyApplications.vue'),
        meta: { title: '我的申请', icon: 'Document' }
      },
      {
        path: 'documents',
        name: 'Documents',
        component: () => import('@/views/teacher/Documents.vue'),
        meta: { title: '文档资料', icon: 'Files' }
      },
      {
        path: 'ai-chat',
        name: 'AiChat',
        component: () => import('@/views/teacher/AiChat.vue'),
        meta: { title: '智能问答', icon: 'ChatDotRound' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = getToken()
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  const userRole = userInfo.role
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    // 已登录用户访问登录页，重定向到对应角色的首页
    if (userRole === 'admin') {
      next('/admin/dashboard')
    } else if (userRole === 'teacher') {
      next('/teacher/dashboard')
    } else {
      next('/')
    }
  } else if (to.path === '/') {
    // 访问根路径时，根据登录状态和角色进行重定向
    if (token && userRole) {
      if (userRole === 'admin') {
        next('/admin/dashboard')
      } else if (userRole === 'teacher') {
        next('/teacher/dashboard')
      } else {
        next('/login')
      }
    } else {
      next('/login')
    }
  } else if (to.meta.role && token && userRole) {
    // 检查角色是否匹配（不区分大小写）
    const routeRole = to.meta.role.toUpperCase()
    if (routeRole === userRole.toUpperCase()) {
      next()
    } else {
      // 角色不匹配，跳转到对应角色的首页
      if (userRole === 'admin') {
        next('/admin/dashboard')
      } else if (userRole === 'teacher') {
        next('/teacher/dashboard')
      } else {
        next('/login')
      }
    }
  } else {
    next()
  }
})

export default router

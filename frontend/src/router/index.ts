// ==================== 文件路径：frontend/src/router/index.ts ====================

import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// ===== 路由表定义 =====
const routes: RouteRecordRaw[] = [
  {
    // 登录页（公开路由，无需认证）
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true },

    
  },

  // router/index.ts
{
  path: '/register',
  name: 'Register',
  component: () => import('@/views/RegisterView.vue'),
  meta: { title: '注册', public: true }
},
  {
    // 主布局，所有需要登录的页面作为其子路由
    path: '/',
    name: 'Layout',
    component: () => import('@/views/LayoutView.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '数据看板', icon: 'DataLine' },
      },
      {
        path: 'calendar',
        name: 'Calendar',
        component: () => import('@/views/CalendarView.vue'),
        meta: { title: '日程日历', icon: 'Calendar' },
      },
      {
        path: 'events',
        name: 'Events',
        component: () => import('@/views/EventsView.vue'),
        meta: { title: '日程管理', icon: 'List' },
      },
      {
        path: 'ai-assistant',
        name: 'AiAssistant',
        component: () => import('@/views/AiAssistantView.vue'),
        meta: { title: 'AI助手', icon: 'ChatDotRound' },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/ProfileView.vue'),
        meta: { title: '个人中心', icon: 'User' },
      },
    ],
  },
]

// ===== 创建路由实例 =====
const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

// ===== 路由守卫：认证检查 =====
router.beforeEach((to, _from, next) => {
  // 公开路由（如登录页）可直接访问
  if (to.meta.public) {
    next()
    return
  }

  // 非公开路由需要检查登录状态
  const token = localStorage.getItem('token')

  if (token) {
    // 已登录，放行
    next()
  } else {
    // 未登录，跳转到登录页，并携带当前路径作为登录后的回跳地址
    next({ path: '/login', query: { redirect: to.fullPath } })
  }
})



export default router
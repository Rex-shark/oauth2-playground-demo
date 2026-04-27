import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/userStore'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginPage.vue'),
    meta: { requiresAuth: false, title: '登入 - OAuth2 Playground' },
  },
  {
    // OAuth2 登入成功後，後端重定向至此頁面（帶 token 參數）
    path: '/auth/callback',
    name: 'AuthCallback',
    component: () => import('@/views/AuthCallbackPage.vue'),
    meta: { requiresAuth: false, title: '登入處理中...' },
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/HomePage.vue'),
    meta: { requiresAuth: true, title: '首頁 - OAuth2 Playground' },
  },
  {
    path: '/',
    redirect: '/home',
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFoundPage.vue'),
    meta: { title: '頁面不存在 - OAuth2 Playground' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守衛：檢查是否已登入
router.beforeEach(async (to, from, next) => {
  // 更新頁面標題
  if (to.meta?.title) {
    document.title = to.meta.title
  }

  const requiresAuth = to.meta?.requiresAuth
  if (requiresAuth === undefined || requiresAuth === false) {
    return next()
  }

  const userStore = useUserStore()

  // 嘗試從伺服器驗證身份
  if (!userStore.isAuthenticated) {
    await userStore.checkAuth()
  }

  if (userStore.isAuthenticated) {
    next()
  } else {
    next({ name: 'Login' })
  }
})

export default router

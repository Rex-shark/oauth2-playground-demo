import axios from 'axios'

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  withCredentials: false, // JWT 不需要 cookie，關閉 credentials
  timeout: 10000,
})

// 請求攔截器：自動帶上 JWT Token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 回應攔截器：統一處理 401
// 注意：不使用 window.location.href 避免跳出 SPA 到後端頁面
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      // 使用 Vue Router 的 history API 導向，而非直接操作 location
      // 避免 /login 被代理到後端 Spring Security 頁面
      if (window.location.pathname !== '/login') {
        window.history.pushState({}, '', '/login')
        window.dispatchEvent(new PopStateEvent('popstate'))
      }
    }
    return Promise.reject(error)
  }
)

/**
 * 取得目前登入使用者資訊
 * GET /api/user/me
 */
export const checkAuthStatus = () => apiClient.get('/api/user/me')

/**
 * 登出
 * POST /api/user/logout
 */
export const logoutApi = () => apiClient.post('/api/user/logout')

import axios from 'axios'

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  withCredentials: true,
  timeout: 10000,
})

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 取得使用者個人資料
 * GET /api/user/profile
 */
export const getUserProfile = () => apiClient.get('/api/user/profile')

/**
 * 取得已綁定的 OAuth 帳戶列表
 * GET /api/user/accounts
 */
export const getConnectedAccounts = () => apiClient.get('/api/user/accounts')

/**
 * 取得登入歷史
 * GET /api/user/login-history
 */
export const getLoginHistory = (limit = 10) =>
  apiClient.get('/api/user/login-history', { params: { limit } })

/**
 * 解除綁定 OAuth 帳戶
 * DELETE /api/user/accounts/{provider}
 */
export const unlinkOAuthAccount = (provider) =>
  apiClient.delete(`/api/user/accounts/${provider}`)

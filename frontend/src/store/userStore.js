import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { checkAuthStatus, logoutApi } from '@/api/authApi'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const isLoading = ref(false)
  const error = ref(null)

  // 是否已登入
  const isAuthenticated = computed(() => !!user.value)

  /**
   * 向後端驗證目前登入狀態
   */
  async function checkAuth() {
    isLoading.value = true
    error.value = null
    try {
      const response = await checkAuthStatus()
      user.value = response.data
    } catch {
      user.value = null
    } finally {
      isLoading.value = false
    }
  }

  /**
   * 設定使用者資料（登入後呼叫）
   */
  function setUser(userData) {
    user.value = userData
    error.value = null
  }

  /**
   * 登出
   */
  async function logout() {
    try {
      await logoutApi()
    } catch {
      // 即使 API 失敗也清除本地狀態
    } finally {
      user.value = null
      error.value = null
      // 清除 JWT Token
      localStorage.removeItem('token')
    }
  }

  return {
    user,
    isLoading,
    error,
    isAuthenticated,
    checkAuth,
    setUser,
    logout,
  }
})

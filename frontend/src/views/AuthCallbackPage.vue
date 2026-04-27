<template>
  <div class="callback-page">
    <el-card class="callback-card" shadow="always">
      <div v-if="isProcessing" class="processing">
        <el-icon class="spinner"><Loading /></el-icon>
        <h2>正在完成登入...</h2>
        <p>請稍候，正在處理您的登入資訊</p>
      </div>
      <div v-else-if="isError" class="error">
        <el-icon class="error-icon"><CircleCloseFilled /></el-icon>
        <h2>登入失敗</h2>
        <p>{{ errorMessage }}</p>
        <el-button type="primary" @click="router.push('/login')">
          返回登入頁
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/userStore'

const router = useRouter()
const userStore = useUserStore()
const isProcessing = ref(true)
const isError = ref(false)
const errorMessage = ref('')

onMounted(async () => {
  try {
    // 從 URL 查詢參數取得 JWT token
    const params = new URLSearchParams(window.location.search)
    const token = params.get('token')
    const error = params.get('error')

    if (error) {
      throw new Error(getErrorMessage(error))
    }

    if (!token) {
      throw new Error('未收到登入 Token，請重試')
    }

    // 儲存 JWT Token
    localStorage.setItem('token', token)

    // 向後端驗證並取得使用者資訊
    await userStore.checkAuth()

    if (!userStore.isAuthenticated) {
      throw new Error('Token 驗證失敗，請重試')
    }

    // 登入成功，導向首頁
    router.replace('/home')
  } catch (err) {
    isProcessing.value = false
    isError.value = true
    errorMessage.value = err.message || '登入過程發生未知錯誤'
    localStorage.removeItem('token')
  }
})

function getErrorMessage(errorCode) {
  const messages = {
    oauth2_failed: 'OAuth2 認證失敗，請重試',
    unsupported_provider: '不支援的登入方式',
    no_email: '無法取得您的電子郵件，請確認帳號設定',
  }
  return messages[errorCode] || `登入失敗（${errorCode}）`
}
</script>

<style lang="scss" scoped>
.callback-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.callback-card {
  width: 90%;
  max-width: 360px;
  border-radius: 20px;

  :deep(.el-card__body) {
    padding: 48px 36px;
    text-align: center;
  }
}

.processing, .error {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;

  h2 {
    font-size: 20px;
    font-weight: 600;
    color: #1a1a2e;
    margin: 0;
  }

  p {
    font-size: 14px;
    color: #888;
    margin: 0;
  }
}

.spinner {
  font-size: 48px;
  color: #667eea;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.error-icon {
  font-size: 48px;
  color: #f56c6c;
}
</style>

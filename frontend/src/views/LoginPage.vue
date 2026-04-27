<template>
  <div class="login-page">
    <!-- 背景動畫層 -->
    <div class="bg-animation">
      <div class="bubble" v-for="n in 6" :key="n"></div>
    </div>

    <div class="login-container">
      <el-card class="login-card" shadow="always">
        <!-- 標題 -->
        <div class="login-header">
          <div class="login-logo">🔐</div>
          <h1>OAuth2 Playground</h1>
          <p class="subtitle">使用第三方帳戶登入練習 OAuth2 認證流程</p>
        </div>

        <!-- OAuth2 提供商按鈕 -->
        <div class="provider-section">
          <p class="section-label">選擇登入方式</p>

          <!-- Google -->
          <el-button
            class="provider-btn google-btn"
            size="large"
            @click="handleLogin('google')"
            :loading="loadingProvider === 'google'"
          >
            <template #icon>
              <img src="https://www.gstatic.com/images/branding/product/1x/googleg_standard_color_128dp.png"
                   alt="Google" class="provider-icon" />
            </template>
            使用 Google 登入
          </el-button>

          <!-- Line -->
          <el-button
            class="provider-btn line-btn"
            size="large"
            @click="handleLogin('line')"
            :loading="loadingProvider === 'line'"
          >
            <template #icon>
              <span class="line-icon">L</span>
            </template>
            使用 LINE 登入
          </el-button>
        </div>

        <!-- 說明 -->
        <div class="login-footer">
          <el-divider>
            <span class="divider-text">關於本專案</span>
          </el-divider>
          <p class="footer-desc">
            本平台為 OAuth2 認證流程的學習練習專案，<br />
            支援 Google 與 LINE 第三方登入。
          </p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const loadingProvider = ref(null)

/**
 * 處理 OAuth2 登入
 * 重定向至後端 Spring Security OAuth2 授權端點
 */
function handleLogin(provider) {
  loadingProvider.value = provider
  ElMessage.info(`正在跳轉至 ${provider.toUpperCase()} 登入頁面...`)
  // Spring Security 會自動處理 OAuth2 授權端點
  setTimeout(() => {
    window.location.href = `/oauth2/authorization/${provider}`
  }, 500)
}
</script>

<style lang="scss" scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
}

// 背景泡泡動畫
.bg-animation {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;

  .bubble {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.08);
    animation: float linear infinite;
    bottom: -200px;

    &:nth-child(1) { width: 80px;  height: 80px;  left: 10%; animation-duration: 12s; animation-delay: 0s; }
    &:nth-child(2) { width: 120px; height: 120px; left: 25%; animation-duration: 15s; animation-delay: 2s; }
    &:nth-child(3) { width: 60px;  height: 60px;  left: 40%; animation-duration: 10s; animation-delay: 1s; }
    &:nth-child(4) { width: 150px; height: 150px; left: 55%; animation-duration: 18s; animation-delay: 3s; }
    &:nth-child(5) { width: 90px;  height: 90px;  left: 70%; animation-duration: 13s; animation-delay: 0.5s; }
    &:nth-child(6) { width: 70px;  height: 70px;  left: 85%; animation-duration: 11s; animation-delay: 4s; }
  }
}

@keyframes float {
  0% { transform: translateY(0) rotate(0deg); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateY(-110vh) rotate(720deg); opacity: 0; }
}

// 登入卡片
.login-container {
  position: relative;
  z-index: 10;
  width: 90%;
  max-width: 440px;
}

.login-card {
  border-radius: 20px;
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.95);

  :deep(.el-card__body) {
    padding: 40px;
  }
}

// 標題區
.login-header {
  text-align: center;
  margin-bottom: 36px;

  .login-logo {
    font-size: 56px;
    margin-bottom: 12px;
    animation: pulse 2s ease-in-out infinite;
  }

  h1 {
    font-size: 28px;
    font-weight: 700;
    color: #1a1a2e;
    margin: 0 0 8px;
  }

  .subtitle {
    font-size: 14px;
    color: #888;
    margin: 0;
    line-height: 1.5;
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.08); }
}

// 提供商按鈕區
.provider-section {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 28px;

  .section-label {
    font-size: 13px;
    color: #aaa;
    text-align: center;
    margin: 0 0 4px;
  }
}

.provider-btn {
  width: 100%;
  height: 52px;
  font-size: 15px;
  font-weight: 500;
  border-radius: 12px;
  transition: all 0.25s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
  }

  &:active {
    transform: translateY(0);
  }
}

.google-btn {
  background: #fff;
  border: 1.5px solid #e0e0e0;
  color: #444;

  &:hover {
    border-color: #4285f4;
    color: #4285f4;
  }
}

.line-btn {
  background: #06c755;
  border-color: #06c755;
  color: #fff;

  &:hover {
    background: #05b84c;
    border-color: #05b84c;
  }
}

.provider-icon {
  width: 20px;
  height: 20px;
  object-fit: contain;
}

.line-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  background: #fff;
  color: #06c755;
  border-radius: 4px;
  font-weight: 900;
  font-size: 13px;
}

// Footer
.login-footer {
  .divider-text {
    font-size: 12px;
    color: #bbb;
  }

  .footer-desc {
    font-size: 12px;
    color: #bbb;
    text-align: center;
    line-height: 1.8;
    margin: 0;
  }
}

// 響應式
@media (max-width: 480px) {
  .login-card {
    :deep(.el-card__body) {
      padding: 28px 24px;
    }
  }

  .login-header h1 {
    font-size: 22px;
  }
}
</style>

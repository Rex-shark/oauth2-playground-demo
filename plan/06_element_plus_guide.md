# Element Plus 前端實現指南

基於 AiAgentDemo 的 Element Plus 使用最佳實踐。

---

## 📚 目錄

1. [Element Plus 安裝和配置](#element-plus-安裝和配置)
2. [主要組件使用](#主要組件使用)
3. [OAuth2 登入頁面實現](#oauth2-登入頁面實現)
4. [用戶儀表板實現](#用戶儀表板實現)
5. [主題定制](#主題定制)
6. [常見組件集合](#常見組件集合)

---

## Element Plus 安裝和配置

### 1. 安裝依賴

```bash
cd frontend
npm install element-plus
npm install @element-plus/icons-vue  # 圖標庫
```

### 2. 主程序入口（main.js）

```javascript
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'

const app = createApp(App)

// 註冊 Element Plus
app.use(ElementPlus)

// 註冊所有圖標
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)

app.mount('#app')
```

### 3. Vite 配置自動導入組件（vite.config.js）

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/oauth2': 'http://localhost:8080'
    }
  }
})
```

---

## 主要組件使用

### Element Plus 核心組件列表

| 組件 | 用途 | 示例 |
|------|------|------|
| `el-button` | 按鈕 | 登入按鈕、確認按鈕 |
| `el-input` | 輸入框 | 用戶名、郵箱輸入 |
| `el-form` | 表單 | 登入表單、編輯表單 |
| `el-card` | 卡片 | 用戶信息卡、帳戶管理卡 |
| `el-dialog` | 對話框 | 確認刪除、綁定帳戶 |
| `el-message` | 消息提示 | 登入成功、錯誤提示 |
| `el-notification` | 通知 | 系統通知 |
| `el-table` | 表格 | 登入歷史、帳戶列表 |
| `el-menu` | 菜單 | 側邊欄導航 |
| `el-layout` | 佈局 | 頁面整體佈局 |
| `el-dropdown` | 下拉菜單 | 用戶菜單 |
| `el-avatar` | 頭像 | 用戶頭像展示 |
| `el-badge` | 徽章 | 未讀通知計數 |
| `el-tag` | 標籤 | 帳戶類型標籤（Google、Line）|
| `el-icon` | 圖標 | 各種 UI 圖標 |
| `el-loading` | 加載 | 頁面加載動畫 |
| `el-empty` | 空狀態 | 無數據提示 |

---

## OAuth2 登入頁面實現

### 登入頁面完整代碼（LoginPage.vue）

使用 Element Plus 的 `el-button`、`el-card`、`el-divider` 等組件：

```vue
<template>
  <div class="login-page">
    <!-- 背景動畫 -->
    <div class="bg-animation"></div>
    
    <div class="login-container">
      <el-card class="login-card" shadow="hover">
        <!-- 標題 -->
        <div class="login-header">
          <h1>🔐 OAuth2 Practice Platform</h1>
          <p>Sign in with your favorite provider</p>
        </div>

        <!-- OAuth2 提供商按鈕 -->
        <div class="provider-buttons">
          <div v-for="provider in providers" :key="provider.id" class="button-group">
            <el-button
              type="primary"
              size="large"
              :icon="provider.icon"
              class="provider-button"
              @click="handleLogin(provider.id)"
            >
              {{ provider.label }}
            </el-button>
            <p class="provider-description">{{ provider.description }}</p>
          </div>
        </div>

        <!-- 分隔線 -->
        <el-divider>Or continue with email</el-divider>

        <!-- 郵箱登入表單（可選） -->
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          @submit.prevent="handleEmailLogin"
        >
          <el-form-item prop="email" label="Email">
            <el-input
              v-model="form.email"
              type="email"
              placeholder="your@example.com"
              :prefix-icon="Mail"
            />
          </el-form-item>
          <el-form-item prop="password" label="Password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="Password"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-button type="success" native-type="submit" class="full-width">
            Sign In
          </el-button>
        </el-form>

        <!-- Footer -->
        <div class="login-footer">
          <p>
            New to OAuth2 Practice?
            <el-link href="#" type="primary">Learn more</el-link>
          </p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Mail, Lock, User, Management, Refrigerator } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)

// OAuth2 提供商配置
const providers = [
  {
    id: 'google',
    label: 'Sign in with Google',
    icon: 'https://www.gstatic.com/images/branding/product/1x/googleg_standard_color_128dp.png',
    description: 'Fast and secure'
  },
  {
    id: 'line',
    label: 'Sign in with LINE',
    icon: 'LineIcon',
    description: 'Popular in Asia'
  },
  {
    id: 'github',
    label: 'Sign in with GitHub',
    icon: 'Github',
    description: 'For developers'
  },
  {
    id: 'facebook',
    label: 'Sign in with Facebook',
    icon: 'Facebook',
    description: 'Instant access'
  }
]

// 郵箱登入表單
const form = ref({
  email: '',
  password: ''
})

const rules = {
  email: [
    { required: true, message: 'Please enter email', trigger: 'blur' },
    { type: 'email', message: 'Please enter valid email', trigger: 'blur' }
  ],
  password: [
    { required: true, message: 'Please enter password', trigger: 'blur' },
    { min: 6, message: 'Password at least 6 characters', trigger: 'blur' }
  ]
}

// OAuth2 登入處理
function handleLogin(provider) {
  ElMessage.info(`Redirecting to ${provider} login...`)
  // 重定向至後端 OAuth2 認證端點
  window.location.href = `/oauth2/authorization/${provider}`
}

// 郵箱登入處理
async function handleEmailLogin() {
  formRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      // TODO: 調用後端登入 API
      ElMessage.success('Login successful!')
      // router.push('/home')
    } catch (error) {
      ElMessage.error(error.message || 'Login failed')
    }
  })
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

  // 背景動畫
  .bg-animation {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: 
      radial-gradient(circle at 20% 50%, rgba(255,255,255,0.1) 0%, transparent 50%),
      radial-gradient(circle at 80% 80%, rgba(255,255,255,0.1) 0%, transparent 50%);
    animation: bgFloat 15s ease-in-out infinite;
  }

  @keyframes bgFloat {
    0%, 100% { transform: translate(0, 0); }
    50% { transform: translate(30px, -30px); }
  }
}

.login-container {
  position: relative;
  z-index: 10;
  width: 90%;
  max-width: 500px;
}

.login-card {
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  padding: 40px;
  
  ::v-deep(.el-card__body) {
    padding: 40px;
  }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  color: #333;

  h1 {
    font-size: 32px;
    margin: 0 0 10px;
    font-weight: 600;
  }

  p {
    margin: 0;
    color: #666;
    font-size: 14px;
  }
}

.provider-buttons {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 30px;

  .button-group {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }

  .provider-button {
    width: 100%;
    height: 48px;
    font-size: 16px;
    font-weight: 500;
    border-radius: 8px;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 16px rgba(0, 0, 0, 0.2);
    }
  }

  .provider-description {
    text-align: center;
    font-size: 12px;
    color: #999;
    margin: 0;
  }
}

::v-deep(.el-divider) {
  margin: 30px 0;
}

.full-width {
  width: 100%;
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  padding-top: 30px;
  border-top: 1px solid #eee;
  font-size: 14px;
  color: #666;

  p {
    margin: 0;
  }
}

// 響應式設計
@media (max-width: 768px) {
  .login-card {
    padding: 25px;
    
    ::v-deep(.el-card__body) {
      padding: 25px;
    }
  }

  .login-header {
    h1 {
      font-size: 24px;
    }
  }

  .provider-buttons {
    gap: 15px;
  }
}
</style>
```

---

## 用戶儀表板實現

### 首頁/儀表板（HomePage.vue）

使用 Element Plus 的 `el-layout`、`el-menu`、`el-card`、`el-table` 等：

```vue
<template>
  <el-container class="home-container">
    <!-- 側邊欄 -->
    <el-aside width="200px">
      <el-menu
        :default-active="$route.path"
        router
        class="el-menu-vertical-demo"
      >
        <el-menu-item index="/home">
          <el-icon><House /></el-icon>
          <span>Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>Profile</span>
        </el-menu-item>
        <el-menu-item index="/accounts">
          <el-icon><Management /></el-icon>
          <span>Accounts</span>
        </el-menu-item>
        <el-menu-item index="/history">
          <el-icon><Clock /></el-icon>
          <span>Login History</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 頂部欄 -->
      <el-header class="header">
        <div class="header-content">
          <h1>OAuth2 Dashboard</h1>
          <div class="user-menu">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :src="user?.picture" />
                <span>{{ user?.name }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    Profile
                  </el-dropdown-item>
                  <el-dropdown-item command="settings">
                    <el-icon><Setting /></el-icon>
                    Settings
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    Logout
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>

      <!-- 主內容區 -->
      <el-main>
        <!-- 歡迎卡片 -->
        <el-card class="welcome-card">
          <div class="welcome-content">
            <h2>Welcome, {{ user?.name }}! 👋</h2>
            <p>You have successfully logged in to the OAuth2 Practice Platform</p>
          </div>
        </el-card>

        <!-- 用戶信息卡片 -->
        <div class="cards-grid">
          <el-card class="info-card">
            <template #header>
              <div class="card-header">
                <span>Profile Information</span>
                <el-button type="text" @click="goToProfile">Edit</el-button>
              </div>
            </template>
            <div class="profile-info">
              <div class="info-item">
                <span class="label">Email:</span>
                <span class="value">{{ user?.email }}</span>
              </div>
              <div class="info-item">
                <span class="label">Name:</span>
                <span class="value">{{ user?.name }}</span>
              </div>
              <div class="info-item">
                <span class="label">Member Since:</span>
                <span class="value">{{ formatDate(user?.createdAt) }}</span>
              </div>
            </div>
          </el-card>

          <!-- 已綁定帳戶卡片 -->
          <el-card class="accounts-card">
            <template #header>
              <div class="card-header">
                <span>Connected Accounts</span>
                <el-button type="text" size="small" @click="showLinkDialog = true">
                  <el-icon><Plus /></el-icon>
                  Link
                </el-button>
              </div>
            </template>
            <div v-if="accounts.length > 0" class="accounts-list">
              <div v-for="account in accounts" :key="account.id" class="account-item">
                <el-tag :type="getProviderType(account.provider)">
                  {{ account.provider.toUpperCase() }}
                </el-tag>
                <span class="email">{{ account.providerEmail }}</span>
                <el-button
                  type="danger"
                  text
                  size="small"
                  @click="unlinkAccount(account.id)"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            <el-empty v-else description="No linked accounts" />
          </el-card>
        </div>

        <!-- 登入歷史表格 -->
        <el-card class="history-card">
          <template #header>
            <div class="card-header">
              <span>Recent Login Activity</span>
            </div>
          </template>
          <el-table :data="loginHistory" stripe>
            <el-table-column prop="loginTime" label="Time" width="180">
              <template #default="scope">
                {{ formatDateTime(scope.row.loginTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="provider" label="Provider" width="100">
              <template #default="scope">
                <el-tag :type="getProviderType(scope.row.provider)">
                  {{ scope.row.provider.toUpperCase() }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="success" label="Status" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.success ? 'success' : 'danger'">
                  {{ scope.row.success ? 'Success' : 'Failed' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="ipAddress" label="IP Address" width="150" />
          </el-table>
        </el-card>
      </el-main>
    </el-container>
  </el-container>

  <!-- 綁定帳戶對話框 -->
  <el-dialog v-model="showLinkDialog" title="Link New Account">
    <div class="link-providers">
      <el-button
        v-for="provider in availableProviders"
        :key="provider"
        type="primary"
        size="large"
        @click="linkAccount(provider)"
      >
        + Link {{ provider }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/userStore'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  House, User, Management, Clock, Setting,
  SwitchButton, Plus, Delete
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const user = ref(null)
const accounts = ref([])
const loginHistory = ref([])
const availableProviders = ref(['google', 'line', 'github', 'facebook'])
const showLinkDialog = ref(false)

onMounted(async () => {
  try {
    // TODO: 獲取用戶數據
    user.value = {
      email: 'user@example.com',
      name: 'John Doe',
      picture: 'https://...',
      createdAt: new Date()
    }
  } catch (error) {
    ElMessage.error('Failed to load user data')
    router.push('/login')
  }
})

function handleCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      handleLogout()
      break
  }
}

function handleLogout() {
  ElMessageBox.confirm('Are you sure to logout?', 'Warning', {
    confirmButtonText: 'Yes',
    cancelButtonText: 'No',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
    ElMessage.success('Logged out successfully')
  })
}

function linkAccount(provider) {
  window.location.href = `/oauth2/authorization/${provider}`
}

function unlinkAccount(accountId) {
  ElMessageBox.confirm(
    'Are you sure to unlink this account?',
    'Warning',
    {
      confirmButtonText: 'Yes',
      cancelButtonText: 'No',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 調用解除綁定 API
      accounts.value = accounts.value.filter(a => a.id !== accountId)
      ElMessage.success('Account unlinked')
    } catch (error) {
      ElMessage.error('Failed to unlink account')
    }
  })
}

function goToProfile() {
  router.push('/profile')
}

function getProviderType(provider) {
  const types = {
    google: 'success',
    line: 'primary',
    github: 'info',
    facebook: 'warning'
  }
  return types[provider] || 'info'
}

function formatDate(date) {
  return date ? new Date(date).toLocaleDateString() : '-'
}

function formatDateTime(date) {
  return date ? new Date(date).toLocaleString() : '-'
}
</script>

<style lang="scss" scoped>
.home-container {
  height: 100vh;
  background-color: #f5f7fa;
}

.el-aside {
  background-color: #fff;
  border-right: 1px solid #dcdfe6;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #dcdfe6;
  padding: 0 20px;
  display: flex;
  align-items: center;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;

  h1 {
    margin: 0;
    font-size: 24px;
    color: #333;
  }

  .user-menu {
    display: flex;
    align-items: center;
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    padding: 5px 10px;
    border-radius: 4px;

    &:hover {
      background-color: #f5f7fa;
    }
  }
}

.el-main {
  padding: 20px;
}

.welcome-card {
  margin-bottom: 20px;

  .welcome-content {
    text-align: center;

    h2 {
      margin: 0 0 10px;
      color: #333;
    }

    p {
      margin: 0;
      color: #666;
      font-size: 14px;
    }
  }
}

.cards-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.info-card,
.accounts-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .profile-info {
    display: flex;
    flex-direction: column;
    gap: 12px;

    .info-item {
      display: flex;
      justify-content: space-between;

      .label {
        font-weight: 500;
        color: #666;
      }

      .value {
        color: #333;
      }
    }
  }

  .accounts-list {
    display: flex;
    flex-direction: column;
    gap: 10px;

    .account-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px;
      border-radius: 4px;
      background-color: #f5f7fa;

      .email {
        flex: 1;
        color: #666;
      }
    }
  }
}

.history-card {
  ::v-deep(.el-table) {
    background-color: transparent;
  }
}

.link-providers {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>
```

---

## 主題定制

### Element Plus 主題定制（variables.scss）

```scss
// Element Plus 主題色
:root {
  // 主色系
  --el-color-primary: #667eea;
  --el-color-primary-light-3: #8a9ef0;
  --el-color-primary-light-5: #a8b9f5;
  --el-color-primary-light-7: #c5d1fa;
  --el-color-primary-light-8: #dde4fd;
  --el-color-primary-light-9: #f0f3ff;
  --el-color-primary-dark-2: #4d5dd4;

  // 成功色
  --el-color-success: #51cf66;
  
  // 警告色
  --el-color-warning: #ffd43b;
  
  // 危險色
  --el-color-danger: #ff6b6b;
  
  // 錯誤色
  --el-color-error: #ff6b6b;
  
  // 信息色
  --el-color-info: #4dabf7;

  // 邊框色
  --el-border-color: #dcdfe6;
  
  // 文本色
  --el-text-color-primary: #303133;
  --el-text-color-regular: #606266;
  --el-text-color-secondary: #909399;
  
  // 背景色
  --el-fill-color-light: #f5f7fa;
  --el-fill-color-lighter: #fafbfc;

  // 間距
  --el-padding-lg: 16px;
  --el-padding-md: 12px;
  --el-padding-sm: 8px;
  --el-padding-xs: 4px;

  // 圓角
  --el-border-radius-base: 4px;
  --el-border-radius-small: 2px;
  --el-border-radius-round: 9999px;

  // 陰影
  --el-box-shadow-base: 0 1px 4px rgba(0, 0, 0, 0.15);
  --el-box-shadow-md: 0 2px 12px rgba(0, 0, 0, 0.15);
  --el-box-shadow-lg: 0 4px 20px rgba(0, 0, 0, 0.15);
}

// 全局樣式
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: #f5f7fa;
  color: var(--el-text-color-primary);
}

// Element Plus 組件覆蓋
::v-deep {
  .el-button--primary {
    --el-button-hover-text-color: #fff;
    --el-button-hover-bg-color: #5568d3;
    --el-button-hover-border-color: #5568d3;
  }

  .el-card {
    --el-card-border-color: #ebeef5;
    border-radius: var(--el-border-radius-base);
  }

  .el-input__wrapper {
    background-color: #fff;
  }

  .el-menu {
    background-color: #fff;
    --el-menu-item-hover-fill: #f5f7fa;
  }

  .el-table {
    --el-table-header-bg-color: #f5f7fa;
  }
}
```

---

## 常見組件集合

### 確認對話框

```vue
<script setup>
import { ElMessageBox } from 'element-plus'

function showConfirm() {
  ElMessageBox.confirm(
    'Are you sure to continue?',
    'Warning',
    {
      confirmButtonText: 'OK',
      cancelButtonText: 'Cancel',
      type: 'warning',
    }
  )
    .then(() => {
      // 確認邏輯
    })
    .catch(() => {
      // 取消邏輯
    })
}
</script>
```

### 加載狀態

```vue
<template>
  <div v-loading="isLoading" element-loading-text="Loading..." class="content">
    Content here
  </div>
</template>

<script setup>
import { ref } from 'vue'

const isLoading = ref(false)
</script>
```

### 消息提示

```javascript
import { ElMessage } from 'element-plus'

// 成功
ElMessage.success('Operation succeeded')

// 錯誤
ElMessage.error('Operation failed')

// 警告
ElMessage.warning('Warning message')

// 信息
ElMessage.info('Information')
```

---

## 響應式設計

Element Plus 內置對響應式設計的支持，使用 `@media` 查詢：

```scss
// 大屏幕（1200px及以上）
@media (min-width: 1200px) {
  // 樣式
}

// 平板（768px-1199px）
@media (max-width: 1199px) and (min-width: 768px) {
  // 樣式
}

// 手機（小於768px）
@media (max-width: 767px) {
  // 樣式
}
```

---

## 最佳實踐

1. **使用自動導入**：配置 `unplugin-auto-import` 和 `unplugin-vue-components` 自動導入組件
2. **主題定制**：使用 CSS 變量覆蓋 Element Plus 主題色
3. **圖標使用**：優先使用 `@element-plus/icons-vue` 的圖標
4. **響應式設計**：使用 Grid 和 Flexbox 實現響應式佈局
5. **無障礙訪問**：使用語義化 HTML 和 ARIA 屬性
6. **性能優化**：懶加載組件，虛擬滾動大列表

---

**最後更新**：2026-04-22  
**參考項目**：AiAgentDemo (my-portal)  
**Element Plus 版本**：2.13+

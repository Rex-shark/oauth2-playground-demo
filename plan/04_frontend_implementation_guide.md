# 前端實現指南

## 前端目錄結構

```
frontend/
├── src/
│   ├── components/              # 可復用組件
│   │   ├── LoginButton.vue      # 單個登入按鈕組件
│   │   ├── UserAvatar.vue       # 用戶頭像組件
│   │   ├── NavBar.vue           # 導航欄
│   │   └── LoadingSpinner.vue   # 加載動畫
│   ├── views/                   # 頁面
│   │   ├── LoginPage.vue        # 登入頁面
│   │   ├── HomePage.vue         # 首頁/儀表板
│   │   ├── ProfilePage.vue      # 個人資料頁面
│   │   └── NotFoundPage.vue     # 404 頁面
│   ├── router/
│   │   └── index.js             # 路由配置
│   ├── store/
│   │   └── userStore.js         # 用戶狀態管理（Pinia）
│   ├── api/
│   │   └── authApi.js           # 認證相關 API 調用
│   │   └── userApi.js           # 用戶相關 API 調用
│   ├── styles/
│   │   ├── main.css             # 全局樣式
│   │   └── variables.css        # CSS 變量
│   ├── App.vue                  # 根組件
│   └── main.js                  # 應用入口
├── public/                      # 靜態資源
├── index.html                   # HTML 模板
├── package.json
├── vite.config.js               # Vite 配置
└── .env.example                 # 環境變量示例
```

---

## 頁面設計與組件

### 1. 登入頁面（LoginPage.vue）

**功能**：
- 展示多個 OAuth2 提供商的登入按鈕
- 重定向至後端 OAuth2 認證端點

**設計稿**：
```
┌─────────────────────────────────────────────┐
│          OAuth2 Practice Platform           │
├─────────────────────────────────────────────┤
│                                             │
│  Sign in with your favorite provider      │
│                                             │
│  ┌─────────────────────────────────────┐  │
│  │  Sign in with Google                │  │
│  └─────────────────────────────────────┘  │
│                                             │
│  ┌─────────────────────────────────────┐  │
│  │  Sign in with Line                  │  │
│  └─────────────────────────────────────┘  │
│                                             │
│  ┌─────────────────────────────────────┐  │
│  │  Sign in with GitHub                │  │
│  └─────────────────────────────────────┘  │
│                                             │
│  ┌─────────────────────────────────────┐  │
│  │  Sign in with Facebook              │  │
│  └─────────────────────────────────────┘  │
│                                             │
└─────────────────────────────────────────────┘
```

**Vue 代碼**：
```vue
<template>
  <div class="login-container">
    <div class="login-box">
      <h1>OAuth2 Practice Platform</h1>
      <p class="subtitle">Sign in with your favorite provider</p>
      
      <div class="provider-buttons">
        <LoginButton 
          v-for="provider in providers" 
          :key="provider.name"
          :provider="provider"
          @click="handleLogin(provider.name)"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import LoginButton from '../components/LoginButton.vue';

const providers = [
  { name: 'google', label: 'Sign in with Google', icon: '🔵' },
  { name: 'line', label: 'Sign in with Line', icon: '🟢' },
  { name: 'github', label: 'Sign in with GitHub', icon: '⚫' },
  { name: 'facebook', label: 'Sign in with Facebook', icon: '🔷' }
];

function handleLogin(provider) {
  // 重定向至後端 OAuth2 認證端點
  window.location.href = `/oauth2/authorization/${provider}`;
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
  padding: 40px;
  text-align: center;
  width: 90%;
  max-width: 500px;
}

.login-box h1 {
  margin: 0 0 10px;
  color: #333;
}

.subtitle {
  color: #999;
  margin-bottom: 30px;
}

.provider-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
}
</style>
```

---

### 2. 首頁/儀表板（HomePage.vue）

**功能**：
- 展示當前登入用戶信息
- 展示已綁定的 OAuth2 帳戶
- 提供登出按鈕

**設計稿**：
```
┌──────────────────────────────────────────────────┐
│  OAuth2 Platform              [Avatar] [Logout]  │
├──────────────────────────────────────────────────┤
│                                                  │
│  Welcome, John Doe                               │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │ Profile Information                        │ │
│  ├────────────────────────────────────────────┤ │
│  │ Email: john@example.com                    │ │
│  │ Name: John Doe                             │ │
│  │ Member Since: 2024-01-15                   │ │
│  └────────────────────────────────────────────┘ │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │ Connected Accounts                         │ │
│  ├────────────────────────────────────────────┤ │
│  │ ✓ Google (john.doe@gmail.com)        [✕]  │ │
│  │ ✓ Line (U1234567890...)              [✕]  │ │
│  └────────────────────────────────────────────┘ │
│                                                  │
│  ┌────────────────────────────────────────────┐ │
│  │ Recent Login Activity                      │ │
│  ├────────────────────────────────────────────┤ │
│  │ 2024-04-22 10:30:00 - Google - Success    │ │
│  │ 2024-04-21 15:45:30 - Line - Success      │ │
│  │ 2024-04-20 09:15:00 - Google - Success    │ │
│  └────────────────────────────────────────────┘ │
│                                                  │
└──────────────────────────────────────────────────┘
```

**Vue 代碼**：
```vue
<template>
  <div class="home-container">
    <NavBar :user="user" @logout="handleLogout" />
    
    <main class="content">
      <section class="welcome-section">
        <h2>Welcome, {{ user?.name }}!</h2>
      </section>

      <section class="profile-section">
        <h3>Profile Information</h3>
        <div class="profile-card">
          <img :src="user?.picture" :alt="user?.name" class="avatar-large" />
          <div class="profile-info">
            <p><strong>Email:</strong> {{ user?.email }}</p>
            <p><strong>Name:</strong> {{ user?.name }}</p>
            <p v-if="user?.createdAt"><strong>Member Since:</strong> {{ formatDate(user.createdAt) }}</p>
          </div>
        </div>
      </section>

      <section class="accounts-section">
        <h3>Connected Accounts</h3>
        <div class="accounts-list">
          <div v-for="account in accounts" :key="account.id" class="account-item">
            <span class="provider-badge">{{ account.provider.toUpperCase() }}</span>
            <span class="provider-email">{{ account.providerEmail }}</span>
            <button @click="unlinkAccount(account.id)" class="unlink-btn">Unlink</button>
          </div>
        </div>
        
        <div v-if="accounts.length < 4" class="link-more">
          <p>Link more accounts:</p>
          <button v-for="provider in availableProviders" :key="provider" 
                  @click="linkAccount(provider)" class="link-btn">
            + {{ provider }}
          </button>
        </div>
      </section>

      <section class="login-history-section">
        <h3>Recent Login Activity</h3>
        <div class="login-history">
          <div v-for="record in loginHistory" :key="record.id" class="history-item">
            <span class="history-time">{{ formatDateTime(record.loginTime) }}</span>
            <span class="history-provider">{{ record.provider }}</span>
            <span class="history-status" :class="{ success: record.success, failed: !record.success }">
              {{ record.success ? 'Success' : 'Failed' }}
            </span>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useUserStore } from '../store/userStore';
import NavBar from '../components/NavBar.vue';
import { getUserProfile, getConnectedAccounts, getLoginHistory, unlinkOAuthAccount } from '../api/userApi';

const router = useRouter();
const userStore = useUserStore();

const user = ref(null);
const accounts = ref([]);
const loginHistory = ref([]);
const availableProviders = ref(['google', 'line', 'github', 'facebook']);

onMounted(async () => {
  try {
    const profileData = await getUserProfile();
    user.value = profileData;
    
    const accountsData = await getConnectedAccounts();
    accounts.value = accountsData;
    
    const historyData = await getLoginHistory(10);
    loginHistory.value = historyData;
    
    // 更新可用提供商列表
    const linkedProviders = accounts.value.map(a => a.provider);
    availableProviders.value = availableProviders.value.filter(p => !linkedProviders.includes(p));
  } catch (error) {
    console.error('Failed to load profile:', error);
    router.push('/login');
  }
});

function handleLogout() {
  userStore.logout();
  router.push('/login');
}

function linkAccount(provider) {
  window.location.href = `/oauth2/authorization/${provider}`;
}

async function unlinkAccount(accountId) {
  if (confirm('Are you sure you want to unlink this account?')) {
    try {
      await unlinkOAuthAccount(accountId);
      accounts.value = accounts.value.filter(a => a.id !== accountId);
    } catch (error) {
      console.error('Failed to unlink account:', error);
    }
  }
}

function formatDate(date) {
  return new Date(date).toLocaleDateString();
}

function formatDateTime(date) {
  return new Date(date).toLocaleString();
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.content {
  max-width: 900px;
  margin: 0 auto;
  padding: 40px 20px;
}

section {
  margin-bottom: 40px;
}

section h3 {
  color: #333;
  margin-bottom: 20px;
  border-bottom: 2px solid #667eea;
  padding-bottom: 10px;
}

.profile-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  gap: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.avatar-large {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
}

.profile-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.profile-info p {
  margin: 5px 0;
  color: #666;
}

.accounts-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
}

.account-item {
  background: white;
  padding: 15px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.provider-badge {
  background: #667eea;
  color: white;
  padding: 5px 10px;
  border-radius: 4px;
  font-weight: bold;
  min-width: 60px;
}

.provider-email {
  flex: 1;
  color: #666;
}

.unlink-btn {
  background: #ff6b6b;
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
}

.unlink-btn:hover {
  background: #ff5252;
}

.link-more {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.link-btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 10px 15px;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
}

.link-btn:hover {
  background: #5568d3;
}

.login-history {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.history-item {
  background: white;
  padding: 15px;
  border-radius: 8px;
  display: flex;
  gap: 20px;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.history-time {
  color: #999;
  min-width: 180px;
}

.history-provider {
  color: #667eea;
  font-weight: bold;
  min-width: 80px;
}

.history-status {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.history-status.success {
  background: #d4edda;
  color: #155724;
}

.history-status.failed {
  background: #f8d7da;
  color: #721c24;
}
</style>
```

---

### 3. 個人資料頁面（ProfilePage.vue）

**功能**：
- 編輯用戶信息
- 管理已綁定的帳戶
- 查看詳細的登入歷史

**実装提示**：
- 使用表單驗證
- 實現撤銷/提交功能
- 添加成功/錯誤提示

---

## 路由配置（router/index.js）

```javascript
import { createRouter, createWebHistory } from 'vue-router';
import { useUserStore } from '../store/userStore';

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/LoginPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('../views/HomePage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('../views/ProfilePage.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFoundPage.vue')
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// 路由守衛 - 檢查身份驗證
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore();
  const requiresAuth = to.meta.requiresAuth;

  if (requiresAuth && !userStore.isAuthenticated) {
    // 嘗試從伺服器檢查身份
    await userStore.checkAuth();
    
    if (!userStore.isAuthenticated) {
      next('/login');
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router;
```

---

## 狀態管理（store/userStore.js）

```javascript
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { checkAuthStatus } from '../api/authApi';

export const useUserStore = defineStore('user', () => {
  const user = ref(null);
  const isLoading = ref(false);
  const error = ref(null);

  const isAuthenticated = computed(() => !!user.value);

  async function checkAuth() {
    isLoading.value = true;
    error.value = null;
    try {
      const response = await checkAuthStatus();
      user.value = response.data;
    } catch (err) {
      user.value = null;
      error.value = err.message;
    } finally {
      isLoading.value = false;
    }
  }

  function logout() {
    user.value = null;
    error.value = null;
  }

  function setUser(userData) {
    user.value = userData;
  }

  return {
    user,
    isLoading,
    error,
    isAuthenticated,
    checkAuth,
    logout,
    setUser
  };
});
```

---

## API 調用模塊（api/authApi.js）

```javascript
import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true // 允許跨域請求帶上 Cookie
});

export const checkAuthStatus = async () => {
  return apiClient.get('/api/user/me');
};

export const logout = async () => {
  return apiClient.post('/api/user/logout');
};
```

---

## Vite 配置（vite.config.js）

```javascript
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  
  server: {
    port: 5173,
    proxy: {
      // 代理 API 請求至後端
      '/oauth2': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path
      }
    }
  },
  
  build: {
    outDir: 'dist',
    sourcemap: false
  }
});
```

---

## 環境變量配置（.env.example）

```
# API 配置
VITE_API_BASE_URL=http://localhost:8080

# 第三方服務配置（若需要前端直接調用）
VITE_GOOGLE_CLIENT_ID=your_google_client_id
VITE_LINE_CLIENT_ID=your_line_client_id
```

---

## 樣式指南

### CSS 變量定義（styles/variables.css）

```css
:root {
  /* 顏色 */
  --primary-color: #667eea;
  --secondary-color: #764ba2;
  --success-color: #51cf66;
  --error-color: #ff6b6b;
  --warning-color: #ffd43b;
  --info-color: #4dabf7;
  
  /* 背景 */
  --bg-primary: #ffffff;
  --bg-secondary: #f5f5f5;
  --bg-tertiary: #eeeeee;
  
  /* 文本 */
  --text-primary: #333333;
  --text-secondary: #666666;
  --text-tertiary: #999999;
  
  /* 間距 */
  --spacing-xs: 4px;
  --spacing-sm: 8px;
  --spacing-md: 16px;
  --spacing-lg: 24px;
  --spacing-xl: 32px;
  
  /* 陰影 */
  --shadow-sm: 0 2px 4px rgba(0, 0, 0, 0.1);
  --shadow-md: 0 4px 8px rgba(0, 0, 0, 0.15);
  --shadow-lg: 0 8px 16px rgba(0, 0, 0, 0.2);
  
  /* 圓角 */
  --radius-sm: 4px;
  --radius-md: 8px;
  --radius-lg: 16px;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'Roboto', 'Oxygen',
    'Ubuntu', 'Cantarell', 'Fira Sans', 'Droid Sans', 'Helvetica Neue',
    sans-serif;
  background-color: var(--bg-secondary);
  color: var(--text-primary);
}
```

---

## 開發注意事項

1. **跨域問題**：使用 Vite 代理或後端 CORS 配置
2. **Session Cookie**：確保 `withCredentials: true`
3. **環境變量**：使用 `.env.local` 存儲敏感信息
4. **錯誤處理**：為所有 API 調用實現錯誤邊界
5. **加載狀態**：在等待 API 響應時顯示加載指示器
6. **響應式設計**：使用 Flexbox/Grid，支持移動設備

---

**最後更新**：2026-04-22  
**狀態**：進行中

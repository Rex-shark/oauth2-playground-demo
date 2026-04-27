<template>
  <el-container class="home-container">
    <!-- 側邊欄 -->
    <el-aside width="220px" class="sidebar">
      <div class="sidebar-logo">
        <span class="logo-icon">🔐</span>
        <span class="logo-text">OAuth2 Playground</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><House /></el-icon>
          <span>儀表板</span>
        </el-menu-item>
        <el-menu-item index="accounts">
          <el-icon><Link /></el-icon>
          <span>綁定帳戶</span>
        </el-menu-item>
        <el-menu-item index="history">
          <el-icon><Clock /></el-icon>
          <span>登入歷史</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 頂部導航 -->
      <el-header class="header">
        <div class="header-left">
          <h2 class="page-title">{{ pageTitle }}</h2>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-trigger">
              <el-avatar :src="userStore.user?.picture" :size="36">
                {{ userStore.user?.name?.charAt(0) || '?' }}
              </el-avatar>
              <span class="user-name">{{ userStore.user?.name || '使用者' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <span class="dropdown-email">{{ userStore.user?.email }}</span>
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>
                  登出
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主內容 -->
      <el-main class="main-content">
        <div v-if="isLoading" class="loading-state">
          <el-skeleton :rows="6" animated />
        </div>

        <template v-else>
          <!-- 儀表板 -->
          <div v-if="activeMenu === 'dashboard'">
            <!-- 歡迎卡片 -->
            <el-card class="welcome-card" shadow="never">
              <div class="welcome-content">
                <el-avatar :src="userStore.user?.picture" :size="64">
                  {{ userStore.user?.name?.charAt(0) || '?' }}
                </el-avatar>
                <div class="welcome-text">
                  <h2>👋 歡迎回來，{{ userStore.user?.name || '使用者' }}！</h2>
                  <p>{{ userStore.user?.email }}</p>
                </div>
              </div>
            </el-card>

            <!-- 統計卡片 -->
            <div class="stats-grid">
              <el-card shadow="never" class="stat-card">
                <div class="stat-content">
                  <div class="stat-icon" style="background: #f0f4ff;">🔗</div>
                  <div>
                    <div class="stat-value">{{ connectedAccounts.length }}</div>
                    <div class="stat-label">已綁定帳戶</div>
                  </div>
                </div>
              </el-card>
              <el-card shadow="never" class="stat-card">
                <div class="stat-content">
                  <div class="stat-icon" style="background: #f0fff4;">📅</div>
                  <div>
                    <div class="stat-value">{{ loginHistory.length }}</div>
                    <div class="stat-label">登入紀錄數</div>
                  </div>
                </div>
              </el-card>
              <el-card shadow="never" class="stat-card">
                <div class="stat-content">
                  <div class="stat-icon" style="background: #fff8f0;">🗓️</div>
                  <div>
                    <div class="stat-value">{{ formatDate(userStore.user?.createdAt) }}</div>
                    <div class="stat-label">加入日期</div>
                  </div>
                </div>
              </el-card>
            </div>

            <!-- 最近登入 -->
            <el-card shadow="never" class="info-card">
              <template #header>
                <div class="card-header">
                  <span>最近登入紀錄</span>
                  <el-button text @click="activeMenu = 'history'">查看全部</el-button>
                </div>
              </template>
              <el-table :data="loginHistory.slice(0, 5)" stripe style="width: 100%">
                <el-table-column label="平台" width="120">
                  <template #default="{ row }">
                    <el-tag :type="row.provider === 'google' ? 'danger' : 'success'" size="small">
                      {{ row.provider?.toUpperCase() }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="登入時間" prop="loginTime">
                  <template #default="{ row }">
                    {{ formatDateTime(row.loginTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="IP 位址" prop="ipAddress" width="140" />
                <el-table-column label="狀態" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.success ? 'success' : 'danger'" size="small">
                      {{ row.success ? '成功' : '失敗' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>

          <!-- 綁定帳戶 -->
          <div v-if="activeMenu === 'accounts'">
            <el-card shadow="never" class="info-card">
              <template #header>
                <div class="card-header">
                  <span>已綁定的第三方帳戶</span>
                </div>
              </template>
              <div v-if="connectedAccounts.length === 0" class="empty-state">
                <p>尚未綁定任何帳戶</p>
              </div>
              <div v-else class="accounts-list">
                <div v-for="account in connectedAccounts" :key="account.id" class="account-item">
                  <div class="account-info">
                    <el-tag :type="account.provider === 'google' ? 'danger' : 'success'" size="large">
                      {{ account.provider?.toUpperCase() }}
                    </el-tag>
                    <div>
                      <div class="account-email">{{ account.providerEmail }}</div>
                      <div class="account-date">綁定於 {{ formatDate(account.createdAt) }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </div>

          <!-- 登入歷史 -->
          <div v-if="activeMenu === 'history'">
            <el-card shadow="never" class="info-card">
              <template #header>
                <div class="card-header">
                  <span>完整登入歷史</span>
                </div>
              </template>
              <el-table :data="loginHistory" stripe style="width: 100%">
                <el-table-column label="平台" width="120">
                  <template #default="{ row }">
                    <el-tag :type="row.provider === 'google' ? 'danger' : 'success'" size="small">
                      {{ row.provider?.toUpperCase() }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="登入時間" prop="loginTime">
                  <template #default="{ row }">
                    {{ formatDateTime(row.loginTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="IP 位址" prop="ipAddress" width="160" />
                <el-table-column label="狀態" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.success ? 'success' : 'danger'" size="small">
                      {{ row.success ? '成功' : '失敗' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </div>
        </template>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/userStore'
import { getConnectedAccounts, getLoginHistory } from '@/api/userApi'
import { ElMessageBox, ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isLoading = ref(true)
const activeMenu = ref('dashboard')
const connectedAccounts = ref([])
const loginHistory = ref([])

const pageTitle = computed(() => {
  const titles = {
    dashboard: '儀表板',
    accounts: '綁定帳戶',
    history: '登入歷史',
  }
  return titles[activeMenu.value] || '儀表板'
})

onMounted(async () => {
  try {
    await userStore.checkAuth()
    // 並行載入帳戶與歷史資料
    const [accountsRes, historyRes] = await Promise.all([
      getConnectedAccounts(),
      getLoginHistory(20),
    ])
    connectedAccounts.value = accountsRes.data
    loginHistory.value = historyRes.data
  } catch (err) {
    ElMessage.error('載入資料失敗，請重新整理')
  } finally {
    isLoading.value = false
  }
})

function handleMenuSelect(key) {
  activeMenu.value = key
}

function handleCommand(command) {
  if (command === 'logout') handleLogout()
}

function handleLogout() {
  ElMessageBox.confirm('確定要登出嗎？', '登出確認', {
    confirmButtonText: '確定登出',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    await userStore.logout()
    ElMessage.success('已成功登出')
    router.push('/login')
  })
}

function formatDate(date) {
  if (!date) return '-'
  return new Date(date).toLocaleDateString('zh-TW')
}

function formatDateTime(date) {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-TW', { hour12: false })
}
</script>

<style lang="scss" scoped>
.home-container {
  height: 100vh;
  background: #f5f7fa;
}

// 側邊欄
.sidebar {
  background: #1e1e2e;
  display: flex;
  flex-direction: column;

  .sidebar-logo {
    padding: 24px 20px;
    display: flex;
    align-items: center;
    gap: 10px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);

    .logo-icon { font-size: 24px; }
    .logo-text {
      color: #fff;
      font-size: 13px;
      font-weight: 600;
      line-height: 1.3;
    }
  }

  .sidebar-menu {
    background: transparent;
    border: none;
    flex: 1;

    :deep(.el-menu-item) {
      color: rgba(255, 255, 255, 0.7);
      border-radius: 8px;
      margin: 4px 10px;

      &:hover, &.is-active {
        background: rgba(102, 126, 234, 0.3);
        color: #fff;
      }
    }
  }
}

// 頂部導航
.header {
  background: #fff;
  border-bottom: 1px solid #eee;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;

  .page-title {
    font-size: 18px;
    font-weight: 600;
    color: #1a1a2e;
    margin: 0;
  }

  .user-trigger {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    padding: 6px 12px;
    border-radius: 8px;
    transition: background 0.2s;
    &:hover { background: #f5f7fa; }
    .user-name { font-size: 14px; color: #333; }
  }

  .dropdown-email {
    font-size: 12px;
    color: #999;
  }
}

// 主內容
.main-content {
  padding: 24px;
  overflow-y: auto;
}

.loading-state { padding: 24px; }

// 歡迎卡片
.welcome-card {
  margin-bottom: 20px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;

  :deep(.el-card__body) { padding: 24px 28px; }

  .welcome-content {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .welcome-text {
    color: #fff;
    h2 { font-size: 20px; font-weight: 600; margin: 0 0 4px; }
    p { font-size: 13px; opacity: 0.8; margin: 0; }
  }
}

// 統計卡片
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;

  @media (max-width: 900px) { grid-template-columns: 1fr 1fr; }
  @media (max-width: 600px) { grid-template-columns: 1fr; }
}

.stat-card {
  border-radius: 12px;

  .stat-content {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 24px;
    flex-shrink: 0;
  }

  .stat-value {
    font-size: 20px;
    font-weight: 700;
    color: #1a1a2e;
  }

  .stat-label {
    font-size: 12px;
    color: #888;
  }
}

// 資料卡片
.info-card {
  border-radius: 12px;
  margin-bottom: 20px;

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-weight: 600;
    color: #1a1a2e;
    font-size: 15px;
  }
}

// 帳戶列表
.accounts-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.account-item {
  padding: 16px;
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  background: #fafafa;

  .account-info {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .account-email {
    font-size: 14px;
    color: #333;
    font-weight: 500;
  }

  .account-date {
    font-size: 12px;
    color: #aaa;
    margin-top: 2px;
  }
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #aaa;
}
</style>

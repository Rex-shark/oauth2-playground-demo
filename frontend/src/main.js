import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import '@/styles/main.scss'

import App from './App.vue'
import router from './router'

const app = createApp(App)

// 註冊 Pinia 狀態管理
app.use(createPinia())

// 註冊 Vue Router
app.use(router)

// 註冊 Element Plus
app.use(ElementPlus)

// 全局註冊所有 Element Plus 圖標
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')

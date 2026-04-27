# OAuth2 第三方登入練習 - 開發計畫

## 項目目標
構建一個 OAuth2 第三方登入練習平台，支持 Google、Line 等多個 OAuth2 提供商，用於學習和演示 OAuth2 認證流程。

## 技術棧（與 AiAgentDemo 保持一致）

### 後端

- **框架**：Spring Boot 3.5.9（Java 21）+ Maven
- **資料庫**：PostgreSQL 16
- **認證**：Spring Security + JWT (JJWT 0.12.6)
- **快取ㄐ**：Redis
- **ORM**：Spring Data JPA + Hibernate
- **API 文檔**：Springdoc OpenAPI (Swagger)
- **驗證**：Spring Validation
- **監控**：Spring Boot Actuator

### 前端

- **框架**：Vue 3.5+
- **構建工具**：Vite 7+
- **UI 組件庫**：Element Plus
- **狀態管理**：Pinia
- **HTTP 客戶端**：Axios
- **CSS 預處理器**：Sass
- **HTML 淨化**：DomPurify
- **Markdown**：Marked.js

### 基礎設施
- **容器化**：Docker + Docker Compose
- **反向代理**：Nginx
- **認證協議**：OAuth 2.0 + OpenID Connect

---

## 開發階段規劃

### **第一階段：基礎架構建設** ✅ 已完成
**完成時間：2026-04-23**

#### 1.1 後端基礎設置

- [x] 更新 pom.xml 依賴（參考 AiAgentDemo）
  - Spring Boot 3.5.13
  - Spring Security + JWT (JJWT 0.12.6)
  - Spring Data JPA
  - PostgreSQL Driver
  - Redis
  - Springdoc OpenAPI (Swagger)
  - Lombok
  - Validation
  - Actuator
  - OAuth2 Client
- [x] 創建項目基本包結構
  - `config/` - SecurityConfig、CorsConfig
  - `controller/` - HealthController
  - `service/` - （第二階段建立）
  - `dto/` - UserDto
  - `model/` - User、OAuthAccount、LoginHistory
  - `security/` - JwtUtil、JwtAuthenticationFilter
  - `repository/` - UserRepository、OAuthAccountRepository、LoginHistoryRepository
- [x] 配置 application.yaml（含開發環境預設值）
  - PostgreSQL 連接
  - Redis 連接
  - JWT 配置
  - Actuator 端點
  - Swagger UI 路徑
  - OAuth2 Client 設定骨架
- [x] 創建 User 實體類（JPA Entity）
- [x] 創建 OAuthAccount 實體類（管理第三方帳戶綁定）
- [x] 創建 LoginHistory 實體類（審計日誌）

#### 1.2 前端基礎設置

- [x] 更新 package.json 依賴（參考 AiAgentDemo 的 my-portal）
  - Vue 3.5+
  - Vite 6.x
  - Element Plus 2.10+
  - Pinia 3.0+
  - Axios 1.9+
  - Sass 1.86+
  - unplugin-auto-import / unplugin-vue-components
- [x] 創建基本的 Vue 項目結構
  - `views/` - LoginPage、HomePage、NotFoundPage
  - `store/` - userStore.js
  - `api/` - authApi.js、userApi.js
  - `router/` - index.js（含路由守衛）
  - `styles/` - main.scss、element-overrides.scss
- [x] 配置路由（登入、首頁、404）
- [x] 配置 Element Plus 主題
- [x] 創建基本的樣式框架（Sass + CSS Variables）
- [x] 配置 Vite 代理和環境變量

#### 1.3 環境配置和基礎設施

- [x] 創建 `.env.example` 文件（含所有環境變數說明）
- [x] 創建 Docker Compose 配置（PostgreSQL 16 + Redis 7）
- [x] 配置後端 CORS 支持（CorsConfig.java）
- [x] application.yaml 加入開發環境預設值（解決環境變數未設定問題）

---

### **第二階段：Google OAuth2 集成** 🚧 進行中
**開始時間：2026-04-23**

#### 2.1 Google 配置
- [ ] 在 Google Cloud Console 創建項目
- [ ] 創建 OAuth 2.0 認證信息（Web application）
- [ ] 獲取 Client ID 和 Client Secret
- [ ] 設置重定向 URI (`http://localhost:8080/login/oauth2/code/google`)

#### 2.2 後端實現

- [ ] 創建 OAuth2SuccessHandler（處理登入成功後的 JWT 產生與重定向）
- [ ] 創建 UserService（findOrCreateUser、綁定 OAuth 帳戶）
- [ ] 實現 UserController 端點
  - `GET /api/user/me` - 獲取當前用戶
  - `GET /api/user/profile` - 獲取用戶資料
  - `POST /api/user/logout` - 登出
  - `GET /api/user/accounts` - 已綁定帳戶列表
  - `GET /api/user/login-history` - 登入歷史
- [ ] 更新 SecurityConfig（整合 OAuth2SuccessHandler）

#### 2.3 前端實現
- [x] 登入頁面已有 Google/LINE 按鈕（第一階段完成）
- [ ] 建立 `/auth/callback` 頁面（接收 JWT token 並儲存）
- [ ] 更新 HomePage 實際從 API 拉取用戶資料
- [ ] 路由守衛整合 JWT 驗證

#### 2.4 測試
- [ ] 手動測試完整的 Google 登入流程
- [ ] 驗證用戶信息正確保存至 PostgreSQL
- [ ] 測試登出功能

---

### **第三階段：Line OAuth2 集成**
**預計時間：1-2 周**

#### 3.1 Line 配置
- [ ] 在 Line Developers Console 創建 Channel
- [ ] 獲取 Channel ID 和 Channel Secret
- [ ] 設置重定向 URI
- [ ] 啟用 Line Login 功能

#### 3.2 後端實現
- [ ] 在 `application.yaml` 配置 Line OAuth2 信息
  ```yaml
  spring:
    security:
      oauth2:
        client:
          registration:
            line:
              client-id: ${LINE_CLIENT_ID}
              client-secret: ${LINE_CLIENT_SECRET}
              redirect-uri: http://localhost:8080/login/oauth2/code/line
              scope: openid,profile,email
              client-authentication-method: post
              authorization-grant-type: authorization_code
          provider:
            line:
              authorization-uri: https://access.line.me/oauth2/v2.1/authorize
              token-uri: https://api.line.me/oauth2/v2.1/token
              user-info-uri: https://api.line.me/v2/profile
              user-name-attribute: userId
  ```
- [ ] 處理 Line 特有的認證流程（如 ID Token 驗證）
- [ ] 創建 Line 用戶信息映射邏輯

#### 3.3 前端實現
- [ ] 在登入頁面添加「使用 Line 登入」按鈕
- [ ] 實現 Line 登入重定向
- [ ] 測試用戶信息展示

#### 3.4 測試
- [ ] 手動測試 Line 登入流程
- [ ] 驗證用戶信息正確保存
- [ ] 測試同一用戶用不同提供商登入的情況

---

### **第四階段：用戶管理與展示**
**預計時間：1-2 周**

#### 4.1 後端用戶管理
- [ ] 創建用戶資料管理端點
  - `GET /api/user/profile` - 獲取用戶資料
  - `PUT /api/user/profile` - 更新用戶資料
  - `POST /api/user/logout` - 登出
- [ ] 實現用戶與第三方帳戶的綁定管理
- [ ] 創建用戶登入歷史記錄功能

#### 4.2 前端用戶頁面
- [ ] 創建個人資料頁面，展示
  - 用戶名、頭像、郵箱
  - 綁定的第三方帳戶
  - 登入歷史
- [ ] 創建已綁定帳戶管理界面
- [ ] 創建解除綁定功能

#### 4.3 會話管理
- [ ] 實現用戶會話存儲（Session 或 JWT Token）
- [ ] 實現登出時清除會話
- [ ] 實現會話過期檢查

---

### **第五階段：高級功能**
**預計時間：2-3 周**

#### 5.1 擴展 OAuth2 提供商（可選）
- [ ] 添加 GitHub OAuth2 支持
- [ ] 添加 Facebook OAuth2 支持
- [ ] 添加 Microsoft OAuth2 支持

#### 5.2 多帳戶綁定
- [ ] 實現一個用戶綁定多個第三方帳戶
- [ ] 創建帳戶綁定/解除綁定的前後端邏輯
- [ ] 實現帳戶綁定衝突處理

#### 5.3 數據持久化優化
- [ ] 創建適當的數據庫架構
  - User 表 - 存儲用戶基本信息
  - OAuthAccount 表 - 存儲第三方帳戶綁定
  - LoginHistory 表 - 記錄登入歷史
- [ ] 添加 JPA/Hibernate 配置
- [ ] 實現數據遷移腳本

#### 5.4 安全增強
- [ ] 實現 CSRF 保護
- [ ] 添加速率限制（Rate Limiting）
- [ ] 實現登入事件審計日誌
- [ ] 添加 HTTPS 配置指南

#### 5.5 前端優化
- [ ] 添加登入狀態加載動畫
- [ ] 實現錯誤處理和提示
- [ ] 添加響應式設計支持移動設備
- [ ] 實現暗黑模式（可選）

---

### **第六階段：測試與部署**
**預計時間：1-2 周**

#### 6.1 後端測試
- [ ] 編寫單元測試（Service、Controller）
- [ ] 編寫集成測試（OAuth2 流程）
- [ ] 測試用戶認證和授權邏輯
- [ ] 編寫 API 文檔（Swagger/OpenAPI）

#### 6.2 前端測試
- [ ] 編寫組件單元測試
- [ ] 編寫端到端測試（E2E）
- [ ] 測試不同網絡狀況下的行為
- [ ] 測試瀏覽器相容性

#### 6.3 部署準備
- [ ] 創建 Docker 配置（可選）
- [ ] 創建部署文檔
- [ ] 配置生產環境變量
- [ ] 準備數據庫遷移腳本

---

## 文件結構參考

```
oauth2-playground-demo/
├── backend/
│   ├── src/main/java/org/example/backend/
│   │   ├── BackendApplication.java
│   │   ├── config/              # OAuth2 配置
│   │   │   └── SecurityConfig.java
│   │   ├── controller/          # REST 控制器
│   │   │   ├── LoginController.java
│   │   │   └── UserController.java
│   │   ├── service/             # 業務邏輯
│   │   │   ├── UserService.java
│   │   │   └── OAuth2UserService.java
│   │   ├── model/               # JPA 實體
│   │   │   ├── User.java
│   │   │   ├── OAuthAccount.java
│   │   │   └── LoginHistory.java
│   │   ├── repository/          # 數據訪問層
│   │   ├── dto/                 # DTO 類
│   │   └── security/            # 安全相關
│   ├── src/main/resources/
│   │   └── application.yaml
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── components/          # Vue 組件
│   │   │   ├── LoginButton.vue
│   │   │   └── UserProfile.vue
│   │   ├── views/               # 頁面
│   │   │   ├── LoginPage.vue
│   │   │   ├── HomePage.vue
│   │   │   └── ProfilePage.vue
│   │   ├── router/
│   │   │   └── index.js
│   │   ├── store/
│   │   │   └── userStore.js
│   │   ├── api/
│   │   │   └── authApi.js
│   │   └── App.vue
│   ├── package.json
│   └── vite.config.js
├── plan/                        # 開發計畫文檔
└── CLAUDE.md
```

---

## 技術選型決策（與 AiAgentDemo 一致）

| 功能 | 選項 | 決策 | 理由 |
|-----|------|------|------|
| Spring Boot | 3.5.x | 3.5.9 | 與 AiAgentDemo 保持一致 |
| Java 版本 | 17 / 21 | Java 21 | 最新 LTS，支持現代特性 |
| 數據庫 | H2 / SQLite / PostgreSQL | PostgreSQL 16 | 生產級，與 AiAgentDemo 統一 |
| 數據庫驅動 | MySQL / PostgreSQL | PostgreSQL Driver | 官方推薦，性能好 |
| 認證方式 | Session / JWT | JWT (JJWT 0.12.6) | 無狀態，適合分布式，與 AiAgentDemo 統一 |
| 緩存方案 | Memcached / Redis | Redis | 支持豐富數據結構，與 AiAgentDemo 統一 |
| 狀態管理 | Pinia / Vuex / Composition API | Pinia | Vue 3 官方推薦 |
| UI 組件庫 | Element Plus / Ant Design / TailwindCSS | Element Plus | 功能完整，與 AiAgentDemo 統一 |
| API 文檔 | Swagger / OpenAPI | Springdoc OpenAPI 2.8.8 | Spring Boot 集成方便 |
| 容器化 | Docker / Kubernetes | Docker + Docker Compose | 輕量級，開發友好 |
| ORM | JPA/Hibernate / MyBatis | JPA/Hibernate | Spring Boot 默認，開箱即用 |

---

## 風險與應對

| 風險 | 影響 | 應對方案 |
|-----|------|--------|
| OAuth2 提供商 API 變更 | 認證失敗 | 定期查看官方文檔，編寫測試 |
| CORS 相關問題 | 前後端無法通信 | 提前配置 CORS，文檔記錄 |
| Token 過期 | 用戶無法訪問 | 實現 Token 刷新機制 |
| 用戶隱私數據洩露 | 安全風險 | 加密敏感數據，HTTPS 部署 |
| 多提供商帳戶綁定衝突 | 數據混亂 | 設計清晰的綁定邏輯和衝突解決方案 |

---

## 參考資源

- [Spring Security OAuth2 官方文檔](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [Google OAuth2 開發者指南](https://developers.google.com/identity/protocols/oauth2)
- [Line Login 開發者指南](https://developers.line.biz/zh-hant/docs/line-login/)
- [Vue 3 官方文檔](https://vuejs.org/)
- [Vite 官方文檔](https://vitejs.dev/)

---

## 進度追蹤

- [x] 第一階段：基礎架構建設 ✅ 2026-04-23
- [ ] 第二階段：Google OAuth2 集成 🚧
- [ ] 第三階段：Line OAuth2 集成
- [ ] 第四階段：用戶管理與展示
- [ ] 第五階段：高級功能
- [ ] 第六階段：測試與部署

---

**最後更新**：2026-04-22  
**維護人**：Rex Liu  
**狀態**：計畫階段

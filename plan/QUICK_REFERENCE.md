# 🚀 快速參考指南

## 與 AiAgentDemo 技術棧對應表

```
oauth2-playground-demo 使用與 AiAgentDemo 完全相同的技術模組
```

### 📋 技術清單

| 層級 | 技術 | 版本 | 備註 |
|-----|------|------|------|
| **後端框架** | Spring Boot | 3.5.9 | 與 AiAgentDemo 同版本 |
| **認證方式** | JWT (JJWT) | 0.12.6 | 無狀態，適合微服務 |
| **數據庫** | PostgreSQL | 16 | 替代 H2，生產級 |
| **緩存** | Redis | 7+ | 會話、Token 緩存 |
| **UI 庫** | Element Plus | 2.13+ | 完整組件庫 |
| **狀態管理** | Pinia | 3.0+ | Vue 3 官方推薦 |
| **HTTP 客戶端** | Axios | 1.13+ | 請求攔截器支持 |
| **容器化** | Docker + Docker Compose | Latest | 一鍵啟動開發環境 |

---

## 📁 計畫文檔導覽

### 按開發角色選擇文檔

#### 🔧 **後端開發者**
```
優先閱讀順序：
1. 05_technology_mapping.md ⭐ 了解技術棧和依賴配置
   ├─ pom.xml 依賴清單
   ├─ application.yaml 配置
   └─ .env 環境變量

2. 01_development_plan.md 了解開發計畫
   └─ Spring Boot 3.5.9 特定配置

3. 03_database_design.md 設計數據層
   ├─ PostgreSQL 初始化腳本
   ├─ JPA Entity 設計
   └─ Repository 實現

4. 02_oauth2_flow_design.md 實現認證邏輯
   ├─ Google OAuth2 流程
   ├─ Line OAuth2 流程
   └─ JWT Token 管理
```

#### 🎨 **前端開發者**
```
優先閱讀順序：
1. 05_technology_mapping.md ⭐ 了解技術棧和前端依賴
   ├─ package.json 配置
   ├─ vite.config.js 設置
   └─ .env 環境變量

2. 06_element_plus_guide.md 學習 UI 組件
   ├─ 登入頁面完整代碼
   ├─ 儀表板完整代碼
   ├─ Element Plus 主題定制
   └─ 響應式設計

3. 04_frontend_implementation_guide.md 了解項目結構
   ├─ 前端目錄結構
   ├─ Pinia 狀態管理
   ├─ Axios API 調用
   └─ 路由配置和守衛

4. 02_oauth2_flow_design.md 理解認證流程
   └─ 前端與後端交互
```

#### 🏗️ **項目經理 / 架構師**
```
優先閱讀順序：
1. README.md - 文檔導覽和快速開始
2. 01_development_plan.md - 開發計畫和時間估算
3. 05_technology_mapping.md - 技術選型和檢查清單
```

---

## 🎯 核心配置速查

### pom.xml 關鍵依賴

```xml
<!-- Spring Boot 版本 -->
<parent>
  <artifactId>spring-boot-starter-parent</artifactId>
  <version>3.5.9</version>
</parent>

<!-- 主要依賴 -->
spring-boot-starter-security       # 安全框架
spring-boot-starter-data-jpa       # ORM
spring-boot-starter-data-redis     # 緩存
spring-data-postgresql             # PostgreSQL 驅動
jjwt (0.12.6)                      # JWT 認證
springdoc-openapi (2.8.8)          # Swagger API 文檔
```

### package.json 關鍵依賴

```json
{
  "dependencies": {
    "vue": "^3.5.26",
    "vite": "^7.3.1",
    "element-plus": "^2.13.1",
    "pinia": "^3.0.4",
    "axios": "^1.13.4",
    "dompurify": "^3.4.0",
    "marked": "^18.0.2"
  }
}
```

### 環境變量 (.env)

```bash
# PostgreSQL
DATABASE_URL=jdbc:postgresql://postgres:5432/oauth2_db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres

# Redis
REDIS_HOST=redis
REDIS_PORT=6379

# JWT（至少 64 字符）
JWT_SECRET=your_very_long_and_secure_jwt_secret_key_here

# OAuth2
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
LINE_CLIENT_ID=your_line_client_id
LINE_CLIENT_SECRET=your_line_client_secret
```

---

## ⚡ 快速啟動（4 步）

### 1️⃣ 複製配置文件

```bash
# 從 AiAgentDemo 複製相關配置
cp /path/to/AiAgentDemo/backend/MyBackend/pom.xml ./backend/
cp /path/to/AiAgentDemo/frontend/my-portal/package.json ./frontend/
cp /path/to/AiAgentDemo/.env.example ./.env.example
```

### 2️⃣ 啟動基礎設施

```bash
# Docker Compose 啟動 PostgreSQL + Redis
docker-compose up -d postgres redis

# 等待服務啟動後創建數據庫
docker exec postgres-oauth2 psql -U postgres -c "CREATE DATABASE oauth2_db;"
```

### 3️⃣ 後端啟動

```bash
cd backend
./mvnw spring-boot:run

# 訪問 Swagger UI
# http://localhost:8080/swagger-ui.html
```

### 4️⃣ 前端啟動

```bash
cd frontend
npm install
npm run dev

# 訪問應用
# http://localhost:5173
```

---

## 📊 技術棧對應圖

```
AiAgentDemo                    oauth2-playground-demo
==================            ==================

MyBackend (Spring Boot 3.5.9)
├─ pom.xml ────────────────> backend/pom.xml
├─ application.yaml ────────> backend/application.yaml
├─ PostgreSQL ───────────────> PostgreSQL 16
├─ Redis ────────────────────> Redis 7+
├─ JWT (JJWT 0.12.6) ──────> JWT 認證
└─ Spring Security ─────────> Spring Security

my-portal (Vue 3 + Vite)
├─ package.json ────────────> frontend/package.json
├─ Element Plus ────────────> Element Plus 2.13+
├─ Pinia ───────────────────> Pinia 狀態管理
├─ Axios ───────────────────> Axios HTTP 客戶端
└─ vite.config.js ─────────> vite.config.js

docker-compose.yml ────────> docker-compose.yml
.env ───────────────────────> .env
```

---

## 🔐 認證流程（JWT 方式）

```
用戶點擊 OAuth2 登入按鈕
        ↓
重定向至 Google/Line OAuth2 頁面
        ↓
用戶授權後返回 authorization code
        ↓
後端 /login/oauth2/code/{provider} 端點
        ↓
交換 Access Token + 獲取用戶信息
        ↓
創建/更新用戶 + 生成 JWT Token
        ↓
返回 JWT Token 至前端
        ↓
前端存儲 Token (localStorage)
        ↓
後續請求 Authorization: Bearer <token>
        ↓
後端 JWT Filter 驗證 Token
```

---

## 📁 重要文檔列表

| 文檔 | 大小 | 重要性 | 用途 |
|------|------|-------|------|
| [05_technology_mapping.md](./05_technology_mapping.md) | 18 KB | ⭐⭐⭐⭐⭐ | 環境搭建必讀 |
| [01_development_plan.md](./01_development_plan.md) | 13 KB | ⭐⭐⭐⭐ | 開發計畫參考 |
| [03_database_design.md](./03_database_design.md) | 15 KB | ⭐⭐⭐⭐ | 數據庫設計 |
| [06_element_plus_guide.md](./06_element_plus_guide.md) | 24 KB | ⭐⭐⭐⭐ | UI 實現代碼 |
| [02_oauth2_flow_design.md](./02_oauth2_flow_design.md) | 13 KB | ⭐⭐⭐ | 認證流程理解 |
| [04_frontend_implementation_guide.md](./04_frontend_implementation_guide.md) | 20 KB | ⭐⭐⭐ | 前端項目結構 |
| [README.md](./README.md) | 11 KB | ⭐⭐⭐ | 文檔導覽 |

---

## 💡 常見問題速答

### Q: 應該先看哪個文檔？
**A**: 看你的角色：
- 後端開發：[05_technology_mapping.md](./05_technology_mapping.md) → [03_database_design.md](./03_database_design.md) → [02_oauth2_flow_design.md](./02_oauth2_flow_design.md)
- 前端開發：[05_technology_mapping.md](./05_technology_mapping.md) → [06_element_plus_guide.md](./06_element_plus_guide.md) → [04_frontend_implementation_guide.md](./04_frontend_implementation_guide.md)

### Q: pom.xml 在哪裡複製？
**A**: `/d/idea/IdeaProjects/AiAgentDemo/backend/MyBackend/pom.xml`

### Q: package.json 在哪裡複製？
**A**: `/d/idea/IdeaProjects/AiAgentDemo/frontend/my-portal/package.json`

### Q: 數據庫用 H2 還是 PostgreSQL？
**A**: **PostgreSQL**（與 AiAgentDemo 保持一致）

### Q: 認證用 Session 還是 JWT？
**A**: **JWT (JJWT 0.12.6)**（與 AiAgentDemo 保持一致）

### Q: UI 組件庫用什麼？
**A**: **Element Plus 2.13+**（與 AiAgentDemo 的 my-portal 一致）

### Q: Docker Compose 怎麼寫？
**A**: 見 [05_technology_mapping.md](./05_technology_mapping.md) 的 docker-compose 配置範本

---

## 🎓 學習路徑

### 新手開發者（3 天快速上手）

```
Day 1: 了解技術棧
├─ 閱讀 README.md (30 分鐘)
├─ 閱讀 05_technology_mapping.md (1 小時)
└─ 設置開發環境 (1 小時)

Day 2: 開始開發
├─ 選擇方向（前端或後端）
├─ 閱讀相應的技術文檔 (1 小時)
└─ 跑通 "Hello World" (1 小時)

Day 3: 實現第一個功能
├─ 實現登入頁面或後端認證端點
└─ 聯調測試 (2 小時)
```

### 有經驗開發者（1 天快速上手）

```
├─ 快速掃一遍 05_technology_mapping.md (20 分鐘)
├─ 複製配置文件，啟動環境 (30 分鐘)
└─ 根據需要參考相應文檔 (按需)
```

---

## 📞 遇到問題？

| 問題類型 | 參考文檔 |
|---------|--------|
| 環境搭建 | [05_technology_mapping.md](./05_technology_mapping.md) - 快速啟動指南 |
| 後端依賴 | [05_technology_mapping.md](./05_technology_mapping.md) - pom.xml 配置 |
| 前端依賴 | [05_technology_mapping.md](./05_technology_mapping.md) - package.json 配置 |
| 數據庫設計 | [03_database_design.md](./03_database_design.md) |
| OAuth2 流程 | [02_oauth2_flow_design.md](./02_oauth2_flow_design.md) |
| 登入頁面實現 | [06_element_plus_guide.md](./06_element_plus_guide.md) - LoginPage 代碼 |
| 用戶儀表板 | [06_element_plus_guide.md](./06_element_plus_guide.md) - HomePage 代碼 |
| JWT 配置 | [05_technology_mapping.md](./05_technology_mapping.md) - application.yaml |
| Element Plus 用法 | [06_element_plus_guide.md](./06_element_plus_guide.md) |

---

## ✅ 開發檢查清單

### 環境搭建
- [ ] 複製了 pom.xml 和 package.json
- [ ] 創建了 .env 文件
- [ ] Docker Compose 成功啟動 PostgreSQL 和 Redis
- [ ] 後端能編譯並訪問 Swagger UI
- [ ] 前端 npm install 成功

### 第一階段（基礎架構）
- [ ] 後端包結構已建立
- [ ] 前端路由已配置
- [ ] PostgreSQL 數據庫已初始化
- [ ] JWT Filter 已配置
- [ ] Element Plus 已集成

### 第二階段（Google OAuth2）
- [ ] Google Client ID/Secret 已配置
- [ ] OAuth2 注冊端點已實現
- [ ] JWT Token 生成邏輯已實現
- [ ] 登入頁面已實現
- [ ] 能成功登入並獲取 Token

### 第三階段（Line OAuth2）
- [ ] Line Client ID/Secret 已配置
- [ ] Line OAuth2 端點已實現
- [ ] 前端已支持 Line 登入

### 第四階段（用戶管理）
- [ ] 用戶資料頁面已實現
- [ ] 帳戶綁定/解除綁定已實現
- [ ] 登入歷史已記錄和展示

---

## 📚 相關資源

- [AiAgentDemo 項目](../../../AiAgentDemo) - 技術參考
- [Spring Boot 3.5.9 文檔](https://docs.spring.io/spring-boot/docs/3.5.9/reference/html/)
- [Spring Security OAuth2 文檔](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [Vue 3 文檔](https://vuejs.org/)
- [Element Plus 文檔](https://element-plus.org/)
- [Pinia 文檔](https://pinia.vuejs.org/)

---

**最後更新**：2026-04-22  
**版本**：1.0  
**狀態**：完整 ✅

---

> 💡 **提示**：將此頁面加入書籤，快速查詢常用信息！

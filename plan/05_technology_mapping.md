# 與 AiAgentDemo 技術映射文檔

本文檔說明如何參考 AiAgentDemo 項目的技術設置來構建 oauth2-playground-demo。

---

## 📊 技術棧對應表

| 功能層 | 組件 | AiAgentDemo | oauth2-playground-demo | 版本 |
|-------|------|------------|----------------------|------|
| **後端框架** | Spring Boot | 3.5.9 | 3.5.9 | `3.5.9` |
| **Java 版本** | Java | 21 | 21 | `21` |
| **構建工具** | Maven | ✓ | ✓ | - |
| **Web 框架** | spring-boot-starter-web | ✓ | ✓ | - |
| **安全框架** | Spring Security | ✓ | ✓ | - |
| **數據訪問** | Spring Data JPA | ✓ | ✓ | - |
| **數據庫** | PostgreSQL 16 | ✓ | ✓ | `16` |
| **驅動程序** | postgresql driver | ✓ | ✓ | - |
| **認證方式** | JWT (JJWT) | ✓ | ✓ | `0.12.6` |
| **緩存** | Redis | ✓ | ✓ | - |
| **驗證框架** | Validation | ✓ | ✓ | - |
| **監控** | Spring Boot Actuator | ✓ | ✓ | - |
| **API 文檔** | Springdoc OpenAPI | ✓ | ✓ | `2.8.8` |
| **代碼生成** | Lombok | ✓ | ✓ | - |
| | | | | |
| **前端框架** | Vue | 3.5.26 | 3.5+ | `3.5+` |
| **構建工具** | Vite | 7.3.1 | 7.0+ | `7.0+` |
| **UI 庫** | Element Plus | 2.13.1 | 2.13+ | `2.13+` |
| **狀態管理** | Pinia | 3.0.4 | 3.0+ | `3.0+` |
| **HTTP 客戶端** | Axios | 1.13.4 | 1.13+ | `1.13+` |
| **HTML 淨化** | DomPurify | 3.4.0 | 3.4+ | `3.4+` |
| **Markdown** | Marked | 18.0.2 | 18.0+ | `18.0+` |
| **CSS 預處理** | Sass | 1.97.3 | 1.97+ | `1.97+` |
| **圖標** | @iconify-json/ep | 1.2.4 | 可選 | - |
| | | | | |
| **容器化** | Docker | ✓ | ✓ | - |
| **編排** | Docker Compose | ✓ | ✓ | - |
| **反向代理** | Nginx | ✓ | ✓ | - |

---

## 🔧 後端依賴配置

### pom.xml 參考（基於 AiAgentDemo）

```xml
<properties>
    <java.version>21</java.version>
    <jjwt.version>0.12.6</jjwt.version>
</properties>

<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- PostgreSQL Driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- JWT (JJWT) -->
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>${jjwt.version}</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>${jjwt.version}</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>${jjwt.version}</version>
        <scope>runtime</scope>
    </dependency>

    <!-- Swagger (SpringDoc OpenAPI) -->
    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <version>2.8.8</version>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>

    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.security</groupId>
        <artifactId>spring-security-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 📦 前端依賴配置

### package.json 參考（基於 AiAgentDemo my-portal）

```json
{
  "name": "oauth2-frontend",
  "version": "0.1.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "vue": "^3.5.26",
    "vue-router": "^4.6.4",
    "pinia": "^3.0.4",
    "axios": "^1.13.4",
    "element-plus": "^2.13.1",
    "@element-plus/icons-vue": "^2.3.1",
    "dompurify": "^3.4.0",
    "marked": "^18.0.2"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^6.0.3",
    "vite": "^7.3.1",
    "sass": "^1.97.3",
    "unplugin-auto-import": "^21.0.0",
    "unplugin-vue-components": "^31.0.0",
    "unplugin-icons": "^23.0.1",
    "@iconify-json/ep": "^1.2.4"
  },
  "engines": {
    "node": "^20.19.0 || >=22.12.0"
  }
}
```

---

## 🐳 Docker Compose 配置

### 參考 AiAgentDemo 的 docker-compose.yml

**key services**:

```yaml
services:
  postgres:
    image: postgres:16-alpine
    container_name: postgres-oauth2
    environment:
      POSTGRES_DB: oauth2_db
      POSTGRES_USER: ${DATABASE_USERNAME}
      POSTGRES_PASSWORD: ${DATABASE_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - app-network

  redis:
    image: redis:7-alpine
    container_name: redis-oauth2
    networks:
      - app-network

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: oauth2-backend
    environment:
      DATABASE_URL: ${DATABASE_URL}
      DATABASE_USERNAME: ${DATABASE_USERNAME}
      DATABASE_PASSWORD: ${DATABASE_PASSWORD}
      REDIS_HOST: ${REDIS_HOST}
      REDIS_PORT: ${REDIS_PORT}
      JWT_SECRET: ${JWT_SECRET}
    networks:
      - app-network

  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: oauth2-frontend
    networks:
      - app-network

  nginx:
    image: nginx:alpine
    container_name: nginx-oauth2
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/conf.d/default.conf:ro
    networks:
      - app-network
    depends_on:
      - backend
      - frontend
```

---

## ⚙️ application.yaml 配置範本

基於 AiAgentDemo 的最佳實踐：

```yaml
spring:
  application:
    name: oauth2-playground
  
  # 資料庫配置
  datasource:
    url: ${DATABASE_URL}
    username: ${DATABASE_USERNAME}
    password: ${DATABASE_PASSWORD}
    driver-class-name: org.postgresql.Driver
  
  # JPA/Hibernate 配置
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: validate  # 生產環境使用 validate，開發用 create-drop
    show-sql: false
    properties:
      hibernate.dialect: org.hibernate.dialect.PostgreSQLDialect
      hibernate.jdbc.batch_size: 20
      hibernate.order_inserts: true
      hibernate.order_updates: true
  
  # Redis 配置
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    timeout: 2000ms
    jedis:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
  
  # Security 配置
  security:
    filter:
      order: 5
    user:
      name: admin
      password: admin123
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope: openid,profile,email
            redirect-uri: http://localhost:8080/login/oauth2/code/google
          line:
            client-id: ${LINE_CLIENT_ID}
            client-secret: ${LINE_CLIENT_SECRET}
            redirect-uri: http://localhost:8080/login/oauth2/code/line
            scope: openid,profile,email
  
  # 驗證配置
  mvc:
    throw-exception-if-no-handler-found: true
    static-path-pattern: /static/**

# 自定義配置
jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000  # 24 小時（毫秒）
  refresh-expiration: 604800000  # 7 天（毫秒）

# 管理和監控
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always

# OpenAPI (Swagger) 文檔配置
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
    use-root-path: true

server:
  port: 8080
  servlet:
    context-path: /
```

---

## 🌍 .env 環境變量配置

基於 AiAgentDemo 的 .env.example：

```bash
# ===== PostgreSQL 配置 =====
DATABASE_URL=jdbc:postgresql://postgres:5432/oauth2_db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=postgres

# ===== Redis 配置 =====
REDIS_HOST=redis
REDIS_PORT=6379

# ===== JWT 配置 =====
# 生成方式（Linux/Mac）：openssl rand -base64 64
# 生成方式（PowerShell）：[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(64))
JWT_SECRET=your_very_long_and_secure_jwt_secret_key_at_least_64_chars_long

# ===== OAuth2 Google 配置 =====
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

# ===== OAuth2 Line 配置 =====
LINE_CLIENT_ID=your_line_client_id
LINE_CLIENT_SECRET=your_line_client_secret

# ===== 應用配置 =====
SPRING_PROFILES_ACTIVE=dev  # dev / prod
```

---

## 📁 後端項目結構對應

基於 AiAgentDemo 的 MyBackend：

```
backend/
├── src/main/java/org/example/oauth2/
│   ├── OAuth2Application.java
│   ├── config/
│   │   ├── SecurityConfig.java          # Spring Security 配置
│   │   ├── JwtConfig.java               # JWT 配置
│   │   ├── RedisConfig.java             # Redis 配置
│   │   ├── CorsConfig.java              # CORS 配置
│   │   └── WebConfig.java               # Web 通用配置
│   ├── controller/
│   │   ├── AuthController.java          # 認證端點
│   │   ├── UserController.java          # 用戶端點
│   │   └── OAuth2Controller.java        # OAuth2 回調端點
│   ├── service/
│   │   ├── UserService.java             # 用戶業務邏輯
│   │   ├── AuthService.java             # 認證業務邏輯
│   │   ├── OAuth2Service.java           # OAuth2 業務邏輯
│   │   └── TokenService.java            # Token 業務邏輯
│   ├── security/
│   │   ├── JwtUtil.java                 # JWT 工具類
│   │   ├── JwtAuthenticationFilter.java # JWT 認證過濾器
│   │   ├── CustomUserDetailsService.java# 用戶詳情服務
│   │   └── OAuth2AuthenticationHandler.java
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   ├── UserDto.java
│   │   └── OAuth2CallbackRequest.java
│   ├── model/
│   │   ├── User.java                    # JPA Entity
│   │   ├── OAuthAccount.java            # OAuth 帳戶綁定
│   │   ├── LoginHistory.java            # 登入歷史
│   │   └── Role.java                    # 角色（可選）
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── OAuthAccountRepository.java
│   │   └── LoginHistoryRepository.java
│   ├── exception/
│   │   ├── OAuth2Exception.java
│   │   ├── JwtException.java
│   │   └── GlobalExceptionHandler.java
│   └── util/
│       ├── PasswordUtil.java
│       └── DateUtil.java
├── src/main/resources/
│   ├── application.yaml
│   ├── application-dev.yaml
│   ├── application-prod.yaml
│   └── db/
│       └── migration/  # Liquibase 或 Flyway 遷移腳本
├── src/test/java/org/example/oauth2/
│   ├── controller/
│   ├── service/
│   └── security/
├── pom.xml
└── Dockerfile
```

---

## 📁 前端項目結構對應

基於 AiAgentDemo 的 my-portal：

```
frontend/
├── src/
│   ├── components/
│   │   ├── LoginButton.vue              # OAuth2 登入按鈕
│   │   ├── NavBar.vue                   # 導航欄（使用 Element Plus）
│   │   ├── UserAvatar.vue               # 用戶頭像
│   │   └── LoadingSpinner.vue           # 加載指示器
│   ├── views/
│   │   ├── LoginPage.vue                # 登入頁面
│   │   ├── HomePage.vue                 # 首頁/儀表板
│   │   ├── ProfilePage.vue              # 個人資料頁面
│   │   └── AccountsPage.vue             # 帳戶管理頁面
│   ├── store/
│   │   └── userStore.js                 # Pinia 用戶狀態
│   ├── api/
│   │   ├── authApi.js                   # 認證 API 調用
│   │   ├── userApi.js                   # 用戶 API 調用
│   │   └── httpClient.js                # Axios 配置和攔截器
│   ├── router/
│   │   └── index.js                     # 路由配置和守衛
│   ├── styles/
│   │   ├── main.scss                    # 全局樣式
│   │   ├── variables.scss               # CSS 變量
│   │   └── element-plus-overrides.scss  # Element Plus 主題定制
│   ├── utils/
│   │   ├── tokenUtil.js                 # Token 工具（本地存儲）
│   │   ├── formatUtil.js                # 格式化工具
│   │   └── validateUtil.js              # 驗證工具
│   ├── App.vue                          # 根組件
│   └── main.js                          # 應用入口
├── public/
│   └── favicon.ico
├── index.html
├── vite.config.js                       # Vite 配置（含代理）
├── package.json
└── Dockerfile
```

---

## 🔐 JWT vs OAuth2 認證流程

### AiAgentDemo 模式（推薦）

```
用戶登入 → OAuth2 提供商認證 → 獲取授權碼
    ↓
後端交換 Access Token → 獲取用戶信息
    ↓
創建/更新用戶 → 生成 JWT Token
    ↓
前端存儲 JWT Token（localStorage/sessionStorage）
    ↓
後續請求在 Authorization Header 中帶上 JWT
    ↓
後端 JWT Filter 驗證 Token
```

**優點**：
- 無狀態認證，適合分布式系統
- JWT Token 可設定過期時間，自動刷新
- 減輕服務器記憶體壓力（不需存儲 Session）
- 支持 API 跨域調用

---

## 🔄 數據遷移腳本參考

### 初始化 PostgreSQL 架構

```sql
-- Users 表
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(100),
    password_hash VARCHAR(255),
    picture_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- OAuth Accounts 表
CREATE TABLE oauth_accounts (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    provider VARCHAR(50) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    provider_email VARCHAR(255),
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(provider, provider_user_id)
);

-- 索引
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_oauth_accounts_user_id ON oauth_accounts(user_id);
CREATE INDEX idx_oauth_accounts_provider ON oauth_accounts(provider, provider_user_id);
```

---

## 🚀 快速啟動指南

### 1. 複製 AiAgentDemo 的配置文件

```bash
# 複製 pom.xml（或根據需要修改）
cp /path/to/AiAgentDemo/backend/MyBackend/pom.xml ./backend/

# 複製 package.json（或根據需要修改）
cp /path/to/AiAgentDemo/frontend/my-portal/package.json ./frontend/
```

### 2. 設置環境變量

```bash
cp .env.example .env
# 編輯 .env，填入 PostgreSQL、Redis、JWT 和 OAuth2 認證信息
```

### 3. 啟動 Docker Compose

```bash
docker-compose up -d postgres redis
# 等待服務啟動

# 創建數據庫架構
docker exec postgres-oauth2 psql -U postgres -c "CREATE DATABASE oauth2_db;"
```

### 4. 開發環境啟動

**後端**：
```bash
cd backend
./mvnw spring-boot:run
# 訪問 http://localhost:8080/swagger-ui.html
```

**前端**：
```bash
cd frontend
npm install
npm run dev
# 訪問 http://localhost:5173
```

---

## 📋 檢查清單

在開始開發前，確保已完成以下配置：

- [ ] `pom.xml` 已更新所有依賴版本（參考本文檔）
- [ ] `package.json` 已更新所有前端依賴版本
- [ ] `.env.example` 已創建並包含所有必要的環境變量
- [ ] `application.yaml` 已配置 PostgreSQL、Redis、JWT
- [ ] Docker Compose 配置文件已準備
- [ ] PostgreSQL 和 Redis 容器已啟動
- [ ] 後端能成功編譯並啟動
- [ ] Swagger UI 可訪問（http://localhost:8080/swagger-ui.html）
- [ ] 前端 Vite 開發服務器可啟動
- [ ] 前端能訪問後端 API（代理配置正確）

---

**最後更新**：2026-04-22  
**參考項目**：AiAgentDemo  
**狀態**：完成 ✅

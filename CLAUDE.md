# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 專案概述

**oauth2-playground-demo** 是一個全棧 OAuth2 演練應用，由以下部分組成：
- **後端**：Spring Boot 3.5.13（Java 21）+ Maven
- **前端**：Vue 3 + Vite

該專案用於演示和測試 OAuth2 認證流程。

## 目錄結構

```
oauth2-playground-demo/
├── backend/              # Spring Boot 後端應用
│   ├── pom.xml          # Maven 配置文件
│   ├── src/
│   │   ├── main/java/org/example/backend/
│   │   └── test/java/org/example/backend/
│   ├── mvnw             # Maven Wrapper (Unix)
│   └── mvnw.cmd         # Maven Wrapper (Windows)
└── frontend/            # Vue 3 + Vite 前端應用
    ├── package.json
    ├── vite.config.js
    ├── index.html
    ├── src/             # Vue 組件和應用程式碼
    └── public/          # 靜態資源
```

## 常見開發命令

### 後端（Spring Boot + Maven）

**構建與執行：**
```bash
cd backend

# 編譯專案
./mvnw clean compile

# 執行測試
./mvnw test

# 執行單個測試類或方法
./mvnw test -Dtest=BackendApplicationTests
./mvnw test -Dtest=BackendApplicationTests#testMethod

# 打包應用
./mvnw clean package

# 執行應用
./mvnw spring-boot:run

# 在 Windows 使用
mvnw clean compile
mvnw test
mvnw spring-boot:run
```

**常用 Maven 生命週期階段：**
- `clean` - 清理 target 目錄
- `compile` - 編譯源代碼
- `test` - 執行單元測試
- `package` - 打包應用為 JAR/WAR
- `install` - 安裝到本機倉庫

### 前端（Vue 3 + Vite）

**開發與構建：**
```bash
cd frontend

# 安裝依賴
npm install

# 啟動開發服務器（通常在 http://localhost:5173）
npm run dev

# 構建生產版本
npm run build

# 預覽生產構建
npm run preview
```

## 技術棧

### 後端
- **框架**：Spring Boot 3.5.13
- **語言**：Java 21
- **構建工具**：Maven 3.x（通過 Maven Wrapper）
- **依賴管理**：
  - `spring-boot-starter` - 核心 Spring Boot 依賴
  - `spring-boot-starter-test` - 測試框架（JUnit 5）
  - `lombok` - Java 代碼生成工具（@Getter、@Setter 等）

### 前端
- **框架**：Vue 3.5.32
- **構建工具**：Vite 8.0.9
- **包管理**：npm
- **模組系統**：ES modules

## 開發工作流

### 後端開發
1. 在 `backend/src/main/java/` 中創建代碼
2. 在 `backend/src/test/java/` 中編寫對應的單元測試
3. 使用 `./mvnw test` 驗證更改
4. 使用 `./mvnw spring-boot:run` 本地執行應用進行集成測試

### 前端開發
1. 在 `frontend/src/` 中創建 Vue 組件
2. 使用 `npm run dev` 啟動開發服務器進行實時預覽
3. 使用 `npm run build` 產生生產版本
4. 訪問 `http://localhost:5173`（或輸出中顯示的端口）進行測試

## 後端架構說明

- **應用入口**：`BackendApplication.java` - 標準的 Spring Boot `@SpringBootApplication` 主類
- **配置文件**：`application.yaml` - Spring Boot 應用配置（目前為基本配置）
- **Java 版本**：Java 21，使用現代 Java 特性

### Maven 項目配置
- 使用 `spring-boot-starter-parent` 作為父 POM 以簡化依賴管理
- Lombok 集成在編譯階段通過註解處理器
- 默認排除 Lombok 依賴於生產 JAR 中

## 前端架構說明

- **應用入口**：`index.html` - 主 HTML 文件（含 Vite 腳本注入點）
- **Vue 應用**：`src/main.js` - 應用初始化（標準 Vue 3 setup）
- **開發服務器**：Vite 提供快速的 HMR（熱模組更換）
- **構建產物**：`dist/` 目錄（執行 `npm run build` 後生成）

## 注意事項

- **Java 版本**：後端要求 Java 21，確保環境配置正確
- **Maven Wrapper**：使用 `./mvnw`（或 Windows 上的 `mvnw.cmd`）而非系統 Maven，以確保版本一致性
- **Node 版本**：建議使用 Node 18+ 以相容 Vite 和 Vue 3
- **跨域問題**：前後端分離開發時，可能需要配置 CORS（後端）或 Vite 代理
- **Lombok**：後端編譯需要 Lombok 註解處理器，IDE 也需要安裝 Lombok 插件支持

## 快速開始

同時開發前後端：

```bash
# 終端 1 - 啟動後端
cd backend
./mvnw spring-boot:run
# 後端通常運行在 http://localhost:8080

# 終端 2 - 啟動前端
cd frontend
npm install
npm run dev
# 前端通常運行在 http://localhost:5173
```

# 開發計畫文檔索引

本目錄包含 OAuth2 第三方登入練習項目的完整開發計畫。

---

## 🎯 快速導航

> **參考項目**：[AiAgentDemo](../../../AiAgentDemo) - 所有技術設置與之保持一致

### 首次閱讀順序
1. 本 README（本文件）
2. [AiAgentDemo 技術映射](./05_technology_mapping.md) ⭐ **必讀** - 了解與參考項目的對應關係
3. [開發計畫總覽](./01_development_plan.md) - 了解項目規劃

---

## 📋 文檔清單

### 1. [開發計畫總覽](./01_development_plan.md)
**概述**：項目的整體開發計畫、階段分解、時間估算和風險管理

**包含內容**：
- ✅ 項目目標和技術棧
- ✅ 6 個開發階段的詳細任務列表
- ✅ 文件結構參考
- ✅ 技術選型決策表
- ✅ 風險分析和應對方案
- ✅ 進度追蹤檢查表

**適合人群**：項目管理者、開發組長

**推薦閱讀**：
- 了解項目規模和時間安排
- 確定當前開發階段
- 追蹤整體進度

---

### 2. [OAuth2 流程設計文檔](./02_oauth2_flow_design.md)
**概述**：詳細的 OAuth2 認證流程設計、Google/Line 特定實現和錯誤處理

**包含內容**：
- ✅ 整體 OAuth2 流程架構圖
- ✅ Google OAuth2 標準流程（6 步）
- ✅ Line OAuth2 特異性說明
- ✅ 登出流程
- ✅ 錯誤處理和常見錯誤碼
- ✅ 會話管理實現
- ✅ 前端狀態管理設計
- ✅ API 端點設計清單

**適合人群**：後端開發者、前端開發者

**推薦閱讀**：
- 實現 OAuth2 認證前必讀
- 需要理解完整的認證流程
- 設計 API 端點時參考

---

### 3. [AiAgentDemo 技術映射](./05_technology_mapping.md) ⭐ **新增**
**概述**：與參考項目 AiAgentDemo 保持一致的完整技術棧配置和實施指南

**包含內容**：
- ✅ 技術棧對應表（後端、前端、基礎設施）
- ✅ pom.xml 完整配置（含所有依賴版本）
- ✅ package.json 完整配置（前端依賴）
- ✅ Docker Compose 配置範本
- ✅ application.yaml 配置範本（PostgreSQL、Redis、JWT）
- ✅ .env 環境變量配置示例
- ✅ 後端項目結構對應
- ✅ 前端項目結構對應
- ✅ JWT vs OAuth2 認證流程比較
- ✅ PostgreSQL 初始化腳本
- ✅ 快速啟動指南（4 步）
- ✅ 完整檢查清單

**適合人群**：所有開發者、項目管理者

**推薦閱讀**：
- **首先閱讀**（設置開發環境必讀）
- 了解與 AiAgentDemo 的技術對應關係
- 複製配置文件時參考
- 環境搭建時的快速參考

---

### 4. [數據庫設計文檔](./03_database_design.md)
**概述**：數據庫架構設計、表結構、JPA Entity 配置和優化策略

**包含內容**：
- ✅ 數據庫架構圖（3 個核心表）
- ✅ Users 表詳細設計（含 JPA Entity）
- ✅ OAuthAccounts 表設計（綁定第三方帳戶）
- ✅ LoginHistory 表設計（審計日誌）
- ✅ Repository 接口設計
- ✅ 初始化 SQL 腳本
- ✅ 業務邏輯示例（UserService）
- ✅ 遷移與版本控制（Liquibase）
- ✅ 性能優化建議和索引策略

**適合人群**：後端開發者、數據庫管理員

**推薦閱讀**：
- 設置數據庫之前必讀
- 實現 Entity 和 Repository 時參考
- 優化數據庫查詢時查閱

---

### 4. [前端實現指南](./04_frontend_implementation_guide.md)
**概述**：Vue 3 + Vite 前端的完整實現指南，包含組件設計、路由、狀態管理

**包含內容**：
- ✅ 前端目錄結構
- ✅ 登入頁面設計稿和完整代碼
- ✅ 首頁/儀表板設計稿和完整代碼
- ✅ 個人資料頁面功能說明
- ✅ 路由配置（含守衛）
- ✅ Pinia 狀態管理實現
- ✅ API 調用模塊
- ✅ Vite 配置（含代理設置）
- ✅ 環境變量配置
- ✅ CSS 變量和樣式指南
- ✅ 開發注意事項

**適合人群**：前端開發者

**推薦閱讀**：
- 開始前端開發之前必讀
- 實現各個頁面時參考
- 配置開發環境時查閱

---

### 5. [Element Plus 前端實現指南](./06_element_plus_guide.md) ⭐ **新增**
**概述**：基於 AiAgentDemo 的 Element Plus 前端實現完整指南，包含所有組件使用和完整代碼示例

**包含內容**：
- ✅ Element Plus 安裝和全局配置
- ✅ Vite 自動導入組件配置
- ✅ 主要 Element Plus 組件速查表（15+ 組件）
- ✅ **OAuth2 登入頁面完整實現代碼**
  - 多提供商登入按鈕
  - Element Plus Button、Card、Input、Form 組件
  - 背景動畫和響應式設計
- ✅ **用戶儀表板完整實現代碼**
  - Layout + Aside + Header 佈局
  - Element Plus Menu、Dropdown、Avatar 組件
  - Card、Table、Tag、Badge 組件
  - 用戶信息、帳戶管理、登入歷史
  - Dialog 對話框和消息提示
- ✅ Element Plus 主題定制（CSS 變量覆蓋）
- ✅ 常見組件集合（確認框、加載、消息提示）
- ✅ 響應式設計和最佳實踐

**適合人群**：前端開發者

**推薦閱讀**：
- **實現 UI 頁面時必讀**（提供完整代碼示例）
- 了解 Element Plus 在此項目中的使用方式
- 組件定制和主題配置參考

---

## 🚀 快速開始

### 第一天：環境搭建和計畫確認
1. 閱讀 [開發計畫總覽](./01_development_plan.md)
2. 確認第一階段（基礎架構建設）的任務
3. 設置開發環境

### 第二天開始：分工開發

**後端開發者**：
1. 依次閱讀：
   - [開發計畫總覽](./01_development_plan.md) - 了解全局
   - [OAuth2 流程設計文檔](./02_oauth2_flow_design.md) - 理解認證流程
   - [數據庫設計文檔](./03_database_design.md) - 設計數據庫

2. 實施步驟：
   - 第一階段：搭建基礎架構（約 1-2 週）
   - 第二階段：集成 Google OAuth2（約 1-2 週）
   - 第三階段：集成 Line OAuth2（約 1-2 週）
   - 第四階段：用戶管理功能（約 1-2 週）

**前端開發者**：
1. 依次閱讀：
   - [開發計畫總覽](./01_development_plan.md) - 了解全局
   - [前端實現指南](./04_frontend_implementation_guide.md) - 前端實現細節
   - [OAuth2 流程設計文檔](./02_oauth2_flow_design.md) - 理解前後端交互

2. 實施步驟：
   - 第一階段：搭建項目結構和路由（約 1-2 週）
   - 第二階段：實現登入頁面和 Google 登入（約 1-2 週）
   - 第三階段：實現 Line 登入（約 1-2 週）
   - 第四階段：實現用戶頁面和帳戶管理（約 1-2 週）

---

## 📊 技術決策矩陣

| 技術方面 | 選型 | 原因 |
|---------|------|------|
| 後端框架 | Spring Boot 3.5.13 | 現代 Java，OAuth2 原生支持 |
| Java 版本 | Java 21 | 最新長期支持版本 |
| 前端框架 | Vue 3 | 易學易用，響應式 |
| 構建工具 | Vite | 快速開發、現代化構建 |
| 數據庫（開發） | H2 | 無需配置，輕量級 |
| 數據庫（生產） | PostgreSQL | 穩定、功能完整 |
| 狀態管理 | Pinia + Composition API | Vue 3 推薦 |
| ORM | JPA/Hibernate | Spring Boot 官方推薦 |
| 認證方式（初期） | Session | 傳統安全，Spring 原生支持 |

---

## 🔄 開發流程

### 代碼提交規範

**分支命名**：
```
feature/OAuth2-{provider}    # 新功能
bugfix/issue-{id}             # 修復
refactor/component-name       # 重構
```

**提交信息**：
```
[Stage-{N}] Component: 簡短描述

詳細說明（可選）
```

### 代碼審查清單

- [ ] 代碼遵循項目風格指南
- [ ] 所有 OAuth2 敏感信息使用環境變量
- [ ] 提交包含必要的單元測試或集成測試
- [ ] 文檔已更新（如有需要）
- [ ] 後端 API 已在 [OAuth2 流程設計文檔](./02_oauth2_flow_design.md) 中文檔化

---

## 🧪 測試清單

### 單元測試
- [ ] UserService CRUD 操作
- [ ] OAuth2 Token 處理邏輯
- [ ] 登入歷史記錄

### 集成測試
- [ ] Google OAuth2 完整流程
- [ ] Line OAuth2 完整流程
- [ ] 用戶登出流程
- [ ] Session 管理

### 前端測試
- [ ] 登入頁面路由正確
- [ ] OAuth2 重定向成功
- [ ] 用戶信息正確顯示
- [ ] 帳戶綁定/解除綁定功能

### 端到端測試 (E2E)
- [ ] 完整登入流程（Google）
- [ ] 完整登入流程（Line）
- [ ] 登出和重新登入
- [ ] 帳戶管理頁面交互

---

## 📚 參考資源

### 官方文檔
- [Spring Security OAuth2](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [Google OAuth 2.0 開發者指南](https://developers.google.com/identity/protocols/oauth2)
- [Line Login 開發者指南](https://developers.line.biz/zh-hant/docs/line-login/)
- [Vue 3 文檔](https://vuejs.org/)
- [Vite 文檔](https://vitejs.dev/)

### 教程和範例
- OAuth2 標準：[RFC 6749](https://tools.ietf.org/html/rfc6749)
- OpenID Connect：[官方規範](https://openid.net/connect/)

---

## 📋 進度跟踪模板

使用以下格式在 Git 或項目管理工具中跟踪進度：

```markdown
## Week 1-2: Phase 1 - 基礎架構建設
- [ ] 添加 Spring Security 依賴
- [ ] 創建項目包結構
- [ ] 配置 application.yaml
- [ ] 創建 User Entity
- [ ] 前端項目結構設置
- [ ] 配置路由基本框架

## Week 3-4: Phase 2 - Google OAuth2 集成
- [ ] Google Cloud Console 配置
- [ ] 後端 OAuth2 配置
- [ ] OAuth2SuccessHandler 實現
- [ ] 前端登入按鈕
- [ ] 測試 Google 登入流程
```

---

## ❓ 常見問題

**Q: 開發時間為多長？**  
A: 完整項目約 6-8 週。不同的團隊規模和經驗可能有所不同。

**Q: 是否可以跳過某些階段？**  
A: 前 3 個階段是必須的。第 5 階段（高級功能）可根據需要跳過。

**Q: 如何處理 Token 刷新？**  
A: 在 [OAuth2 流程設計文檔](./02_oauth2_flow_design.md) 的錯誤處理部分有說明。

**Q: 是否支持多語言？**  
A: 當前文檔為繁體中文。API 端點返回的數據可以支持多語言。

---

## 📞 反饋與改進

如果您發現文檔中的問題或有改進建議，請：
1. 創建 Issue 說明問題
2. 或直接提交 Pull Request 修改

---

**文檔最後更新**：2026-04-22  
**維護者**：Rex Liu  
**狀態**：計畫階段 ✅ 完成

---

## 📖 使用建議

1. **首次閱讀**：按順序閱讀所有文檔，建立全局認識
2. **開發參考**：根據當前開發階段選擇相關文檔查閱
3. **問題排查**：使用文檔中的流程圖和代碼示例進行對標檢查
4. **知識沉澱**：將學習筆記記錄到對應文檔的相關章節

---

祝開發順利！🚀

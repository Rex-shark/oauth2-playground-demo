# OAuth2 流程設計文檔

## 整體流程架構

```
┌─────────────┐                     ┌──────────────┐                ┌──────────────┐
│   用戶瀏覽器  │                     │  Vue前端應用  │                │ Spring Boot  │
│   (Resource │                     │   (Client)   │                │ (Resource    │
│   Owner)    │                     │              │                │  Server)     │
└─────────────┘                     └──────────────┘                └──────────────┘
      │                                    │                              │
      │  1. 點擊「使用Google登入」          │                              │
      ├──────────────────────────────────>│                              │
      │                                    │ 2. 導向 Google OAuth URL     │
      │<───────────────────────────────────┤ (/oauth2/authorization/    │
      │                                    │  google)                   │
      │  3. 重定向至 Google                 │                              │
      │───────────────────────────────>Google OAuth Server
      │  (用戶同意授權)                    │                              │
      │<───────────────────────────────Google Authorization Code
      │                                    │                              │
      │  4. 重定向回應用                   │                              │
      ├──────────────────────────────────>│                              │
      │ (帶有 authorization code)          │ 5. 攔截 /login/oauth2/code/ │
      │                                    │    google?code=xxx         │
      │                                    ├─────────────────────────────>│
      │                                    │                              │
      │                                    │ 6. 後端用 code 換 access     │
      │                                    │    token                     │
      │                                    │ 7. 用 access token 獲取用    │
      │                                    │    戶信息                     │
      │                                    │ 8. 創建/更新用戶             │
      │                                    │ 9. 創建會話                  │
      │                                    │ 10. 重定向至前端首頁         │
      │<───────────────────────────────────┤ (帶 session)                │
      │                                    │<────────────────────────────┤
      │  訪問受保護資源                      │                              │
      ├──────────────────────────────────>│ 用 session 驗證              │
      │                                    ├─────────────────────────────>│
      │<───────────────────────────────────┤<────────────────────────────┤
      │ (返回用戶數據)                      │                              │
```

---

## Google OAuth2 標準流程

### 1. 初始化登入請求

**前端操作**：
```javascript
// 用戶點擊「使用 Google 登入」按鈕
function handleGoogleLogin() {
  // Spring Security 會自動處理 OAuth2 授權端點
  window.location.href = '/oauth2/authorization/google';
}
```

### 2. 授權請求（Spring Security 自動處理）

Spring Security 會構造授權請求：
```
GET https://accounts.google.com/o/oauth2/v2/auth?
  client_id={GOOGLE_CLIENT_ID}&
  redirect_uri=http://localhost:8080/login/oauth2/code/google&
  response_type=code&
  scope=openid%20profile%20email&
  state=xyz123
```

### 3. 用戶授權與授權碼返回

- 用戶在 Google 登入並同意授權
- Google 將用戶重定向回應用，帶有授權碼（code）

```
GET http://localhost:8080/login/oauth2/code/google?
  code=4/0AX4XfWh...&
  state=xyz123
```

### 4. 後端交換 Access Token

**Spring Security 自動處理**（無需手動編碼）：
```http
POST https://oauth2.googleapis.com/token HTTP/1.1

client_id={GOOGLE_CLIENT_ID}&
client_secret={GOOGLE_CLIENT_SECRET}&
code=4/0AX4XfWh...&
grant_type=authorization_code&
redirect_uri=http://localhost:8080/login/oauth2/code/google
```

**Response**：
```json
{
  "access_token": "ya29.a0AfH6SMB...",
  "expires_in": 3599,
  "refresh_token": "1//0gF...",
  "scope": "openid profile email",
  "token_type": "Bearer"
}
```

### 5. 獲取用戶信息

```http
GET https://www.googleapis.com/oauth2/v2/userinfo HTTP/1.1
Authorization: Bearer ya29.a0AfH6SMB...
```

**Response**：
```json
{
  "id": "123456789",
  "email": "user@gmail.com",
  "verified_email": true,
  "name": "John Doe",
  "picture": "https://lh3.googleusercontent.com/...",
  "given_name": "John",
  "family_name": "Doe",
  "locale": "en"
}
```

### 6. 後端處理用戶信息

```java
// OAuth2SuccessHandler.java
@Override
public void onAuthenticationSuccess(
    HttpServletRequest request,
    HttpServletResponse response,
    Authentication authentication) throws IOException {
    
    OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
    Map<String, Object> attributes = token.getPrincipal().getAttributes();
    
    String email = (String) attributes.get("email");
    String name = (String) attributes.get("name");
    String picture = (String) attributes.get("picture");
    String googleId = (String) attributes.get("id");
    String provider = token.getAuthorizedClientRegistrationId(); // "google"
    
    // 創建或更新用戶
    User user = userService.findOrCreateUser(
        email, name, picture, provider, googleId);
    
    // 創建會話
    request.getSession().setAttribute("user", user);
    
    // 重定向至首頁
    response.sendRedirect("http://localhost:5173/home");
}
```

---

## Line OAuth2 流程

### 特異性說明

Line OAuth2 與 Google 類似，但有以下特點：

#### 授權請求
```
GET https://access.line.me/oauth2/v2.1/authorize?
  response_type=code&
  client_id={LINE_CHANNEL_ID}&
  redirect_uri=http://localhost:8080/login/oauth2/code/line&
  state=xyz123&
  scope=openid%20profile%20email
```

#### Token 交換
```http
POST https://api.line.me/oauth2/v2.1/token HTTP/1.1

grant_type=authorization_code&
code=123abc&
client_id={LINE_CHANNEL_ID}&
client_secret={LINE_CHANNEL_SECRET}&
redirect_uri=http://localhost:8080/login/oauth2/code/line
```

**Response 包含 ID Token**（JWT 格式）：
```json
{
  "access_token": "nHuyWiSdspapg...",
  "token_type": "Bearer",
  "expires_in": 2592000,
  "refresh_token": "n...HUY=",
  "id_token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

#### 獲取用戶信息
```http
GET https://api.line.me/v2/profile HTTP/1.1
Authorization: Bearer nHuyWiSdspapg...
```

**Response**：
```json
{
  "userId": "U1234567890abcdef1234567890abcdef",
  "displayName": "LINE taro",
  "pictureUrl": "https://example.com/abcdefg",
  "statusMessage": "Hello, LINE!"
}
```

---

## 登出流程

### 前端
```javascript
// UserService.js
async function logout() {
  try {
    await api.post('/api/user/logout');
    // 清除本地狀態
    userStore.clearUser();
    // 重定向至登入頁
    router.push('/login');
  } catch (error) {
    console.error('Logout failed', error);
  }
}
```

### 後端
```java
// LoginController.java
@PostMapping("/logout")
public ResponseEntity<?> logout(HttpServletRequest request) {
    request.getSession().invalidate();
    return ResponseEntity.ok("Logged out successfully");
}
```

---

## 錯誤處理流程

### OAuth2 認證失敗

```
┌──────────────┐                ┌──────────────┐
│   前端應用    │                │ Spring Boot  │
└──────────────┘                └──────────────┘
      │                              │
      │ 訪問受保護資源 (無會話)        │
      ├─────────────────────────────>│
      │ GET /api/user/profile        │
      │                              │
      │                 401 Unauthorized
      │<─────────────────────────────┤
      │                              │
      │ 重定向至登入頁                 │
      └─────────────────────────────>│
```

### 常見錯誤碼

| 錯誤碼 | 描述 | 處理方式 |
|-------|------|--------|
| `invalid_request` | 請求格式錯誤 | 檢查參數 |
| `unauthorized_client` | 客戶端未授權 | 檢查 Client ID/Secret |
| `invalid_scope` | 無效的權限範圍 | 檢查 scope 配置 |
| `access_denied` | 用戶拒絕授權 | 提示用戶重試 |
| `server_error` | OAuth2 提供商錯誤 | 重試或顯示錯誤訊息 |

---

## 會話管理

### 會話創建
```java
HttpSession session = request.getSession(true);
session.setAttribute("user", user);
session.setAttribute("loginTime", System.currentTimeMillis());
session.setMaxInactiveInterval(3600); // 1 小時超時
```

### 會話驗證（Spring Security 攔截器）
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/user/**").authenticated()
                .anyRequest().permitAll()
            )
            .oauth2Login()
            .successHandler(new OAuth2SuccessHandler())
            .and()
            .logout()
            .logoutUrl("/api/user/logout")
            .logoutSuccessUrl("/login");
        
        return http.build();
    }
}
```

---

## 前端狀態管理

### Pinia Store（推薦）或 Composition API

```javascript
// stores/userStore.js
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useUserStore = defineStore('user', () => {
  const user = ref(null);
  const isLoading = ref(false);
  const error = ref(null);

  const isAuthenticated = computed(() => !!user.value);

  async function checkAuth() {
    isLoading.value = true;
    try {
      const response = await fetch('/api/user/me');
      if (response.ok) {
        user.value = await response.json();
      } else {
        user.value = null;
      }
    } catch (err) {
      error.value = err.message;
      user.value = null;
    } finally {
      isLoading.value = false;
    }
  }

  function logout() {
    user.value = null;
  }

  return {
    user,
    isLoading,
    error,
    isAuthenticated,
    checkAuth,
    logout
  };
});
```

---

## API 端點設計

### 認證相關端點

| 方法 | 端點 | 說明 | 認証要求 |
|-----|------|------|--------|
| POST | `/oauth2/authorization/{provider}` | 初始化 OAuth2 流程 | 不需要 |
| GET | `/login/oauth2/code/{provider}` | OAuth2 回調端點 | 自動處理 |
| POST | `/api/user/logout` | 登出 | 需要認證 |
| GET | `/api/user/me` | 獲取當前用戶信息 | 需要認証 |
| PUT | `/api/user/profile` | 更新用戶資料 | 需要認証 |
| GET | `/api/user/accounts` | 獲取已綁定帳戶 | 需要認証 |
| POST | `/api/user/accounts/link` | 綁定新帳戶 | 需要認証 |
| DELETE | `/api/user/accounts/{provider}` | 解除綁定 | 需要認証 |

---

**最後更新**：2026-04-22  
**狀態**：進行中

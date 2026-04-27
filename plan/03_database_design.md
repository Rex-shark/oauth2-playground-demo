# 數據庫設計文檔

## 數據庫選擇

### 開發環境
- **H2 Database**（嵌入式，無需額外配置）

### 生產環境（可選）
- **PostgreSQL** 或 **MySQL**

---

## 數據庫架構圖

```
┌────────────────┐
│     Users      │
├────────────────┤
│ id (PK)        │
│ email          │
│ name           │
│ picture        │
│ created_at     │
│ updated_at     │
└────────────────┘
       │ 1
       │
       │ n
       └─────────────────┐
                         │
                    ┌────────────────────┐
                    │  OAuthAccounts     │
                    ├────────────────────┤
                    │ id (PK)            │
                    │ user_id (FK)       │
                    │ provider           │
                    │ provider_user_id   │
                    │ provider_email     │
                    │ refresh_token      │
                    │ access_token       │
                    │ created_at         │
                    │ updated_at         │
                    └────────────────────┘

       │ 1
       │
       │ n
       └─────────────────┐
                         │
                    ┌──────────────────┐
                    │  LoginHistory    │
                    ├──────────────────┤
                    │ id (PK)          │
                    │ user_id (FK)     │
                    │ provider         │
                    │ login_time       │
                    │ logout_time      │
                    │ ip_address       │
                    │ user_agent       │
                    │ success          │
                    │ error_message    │
                    └──────────────────┘
```

---

## 數據表詳細設計

### 1. Users 表（用戶基本信息）

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255),
    picture VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

**說明**：
- `id` - 用戶唯一標識
- `email` - 用戶郵箱（唯一，用於登入）
- `name` - 用戶名稱
- `picture` - 用戶頭像 URL
- `created_at` - 創建時間
- `updated_at` - 最後更新時間

**JPA Entity**：
```java
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    private String name;
    
    private String picture;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<OAuthAccount> oauthAccounts = new HashSet<>();
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LoginHistory> loginHistory = new ArrayList<>();
}
```

---

### 2. OAuthAccounts 表（第三方帳戶綁定）

```sql
CREATE TABLE oauth_accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    provider_email VARCHAR(255),
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_provider_user (provider, provider_user_id)
);
```

**說明**：
- `id` - 帳戶綁定記錄的唯一標識
- `user_id` - 關聯的用戶 ID
- `provider` - OAuth2 提供商（google、line、github、facebook 等）
- `provider_user_id` - 提供商中的用戶唯一ID
- `provider_email` - 提供商中的用戶郵箱
- `access_token` - 訪問令牌
- `refresh_token` - 刷新令牌（用於獲取新的 access_token）
- `token_expires_at` - Token 過期時間
- `created_at` / `updated_at` - 時間戳

**JPA Entity**：
```java
@Entity
@Table(name = "oauth_accounts")
@Data
@NoArgsConstructor
public class OAuthAccount {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String provider;  // "google", "line", etc.
    
    @Column(nullable = false)
    private String providerUserId;
    
    private String providerEmail;
    
    @Column(columnDefinition = "TEXT")
    private String accessToken;
    
    @Column(columnDefinition = "TEXT")
    private String refreshToken;
    
    private LocalDateTime tokenExpiresAt;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    // 檢查 token 是否已過期
    public boolean isTokenExpired() {
        return tokenExpiresAt != null && 
               LocalDateTime.now().isAfter(tokenExpiresAt);
    }
}
```

---

### 3. LoginHistory 表（登入歷史記錄）

```sql
CREATE TABLE login_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    logout_time TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    success BOOLEAN DEFAULT TRUE,
    error_message VARCHAR(500),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```

**說明**：
- `id` - 登入記錄的唯一標識
- `user_id` - 用戶 ID
- `provider` - 使用的 OAuth2 提供商
- `login_time` - 登入時間
- `logout_time` - 登出時間（可為 NULL，表示未登出）
- `ip_address` - 用戶 IP 地址（用於審計）
- `user_agent` - 用戶 User-Agent（用於審計）
- `success` - 登入是否成功
- `error_message` - 如果登入失敗，記錄錯誤信息

**JPA Entity**：
```java
@Entity
@Table(name = "login_history")
@Data
@NoArgsConstructor
public class LoginHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    private String provider;
    
    @CreationTimestamp
    private LocalDateTime loginTime;
    
    private LocalDateTime logoutTime;
    
    private String ipAddress;
    
    private String userAgent;
    
    @Column(nullable = false)
    private Boolean success = true;
    
    private String errorMessage;
}
```

---

## 數據訪問層（Repository）

### UserRepository
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

### OAuthAccountRepository
```java
@Repository
public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Long> {
    Optional<OAuthAccount> findByProviderAndProviderUserId(
        String provider, 
        String providerUserId
    );
    
    Optional<OAuthAccount> findByUserIdAndProvider(
        Long userId, 
        String provider
    );
    
    List<OAuthAccount> findByUserId(Long userId);
}
```

### LoginHistoryRepository
```java
@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {
    List<LoginHistory> findByUserIdOrderByLoginTimeDesc(Long userId, Pageable pageable);
    
    List<LoginHistory> findByUserIdAndLoginTimeAfter(Long userId, LocalDateTime time);
}
```

---

## 初始化腳本

### H2 數據庫初始化（application.yaml）

```yaml
spring:
  h2:
    console:
      enabled: true
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop  # 開發環境：自動創建表
    show-sql: true
```

### 數據庫初始化 SQL（schema.sql）

```sql
-- 由 Hibernate 自動生成，若需要自定義可在 resources/schema.sql 中定義

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255),
    picture VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS oauth_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    provider_user_id VARCHAR(255) NOT NULL,
    provider_email VARCHAR(255),
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_provider_user (provider, provider_user_id)
);

CREATE TABLE IF NOT EXISTS login_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    logout_time TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    success BOOLEAN DEFAULT TRUE,
    error_message VARCHAR(500),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_oauth_accounts_user_id ON oauth_accounts(user_id);
CREATE INDEX idx_oauth_accounts_provider_id ON oauth_accounts(provider, provider_user_id);
CREATE INDEX idx_login_history_user_id ON login_history(user_id);
CREATE INDEX idx_login_history_login_time ON login_history(login_time);
```

---

## 業務邏輯示例

### UserService - 創建或更新用戶

```java
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final OAuthAccountRepository oauthAccountRepository;
    
    /**
     * 根據 OAuth2 認證信息創建或更新用戶
     */
    public User findOrCreateUser(String email, String name, String picture, 
                                  String provider, String providerUserId) {
        
        // 1. 查找已有的 OAuth 帳戶
        Optional<OAuthAccount> existingAccount = oauthAccountRepository
            .findByProviderAndProviderUserId(provider, providerUserId);
        
        if (existingAccount.isPresent()) {
            // 帳戶已存在，更新用戶信息
            User user = existingAccount.get().getUser();
            user.setName(name);
            user.setPicture(picture);
            return userRepository.save(user);
        }
        
        // 2. 檢查是否存在相同郵箱的用戶
        Optional<User> existingUser = userRepository.findByEmail(email);
        User user;
        
        if (existingUser.isPresent()) {
            // 郵箱相同，綁定到現有用戶
            user = existingUser.get();
        } else {
            // 創建新用戶
            user = new User();
            user.setEmail(email);
            user.setName(name);
            user.setPicture(picture);
            user = userRepository.save(user);
        }
        
        // 3. 創建 OAuth 帳戶綁定
        OAuthAccount account = new OAuthAccount();
        account.setUser(user);
        account.setProvider(provider);
        account.setProviderUserId(providerUserId);
        account.setProviderEmail(email);
        oauthAccountRepository.save(account);
        
        return user;
    }
    
    /**
     * 保存或更新 OAuth Token
     */
    public void updateOAuthToken(String provider, String providerUserId, 
                                 String accessToken, String refreshToken, 
                                 int expiresIn) {
        OAuthAccount account = oauthAccountRepository
            .findByProviderAndProviderUserId(provider, providerUserId)
            .orElseThrow(() -> new RuntimeException("OAuth account not found"));
        
        account.setAccessToken(accessToken);
        account.setRefreshToken(refreshToken);
        account.setTokenExpiresAt(LocalDateTime.now().plusSeconds(expiresIn));
        
        oauthAccountRepository.save(account);
    }
}
```

---

## 遷移與版本控制

### 使用 Liquibase（可選，用於生產環境）

```yaml
# pom.xml
<dependency>
    <groupId>org.liquibase</groupId>
    <artifactId>liquibase-core</artifactId>
</dependency>

# application.yaml
spring:
  liquibase:
    change-log: classpath:db/changelog/db.changelog-master.yaml
    enabled: true
```

### 變更日誌示例（db/changelog/db.changelog-master.yaml）

```yaml
databaseChangeLog:
  - changeSet:
      id: 1
      author: developer
      changes:
        - createTable:
            tableName: users
            columns:
              - column:
                  name: id
                  type: BIGINT
                  autoIncrement: true
                  constraints:
                    primaryKey: true
              - column:
                  name: email
                  type: VARCHAR(255)
                  constraints:
                    nullable: false
                    unique: true
              # ... 其他列
```

---

## 性能優化

### 索引策略

```sql
-- 頻繁查詢的列應加索引
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_oauth_accounts_user_id ON oauth_accounts(user_id);
CREATE INDEX idx_oauth_accounts_provider_id ON oauth_accounts(provider, provider_user_id);
CREATE INDEX idx_login_history_user_id ON login_history(user_id);
CREATE INDEX idx_login_history_login_time ON login_history(login_time);
```

### JPA 優化建議

```java
// 1. 使用 FetchType.LAZY 避免 N+1 查詢問題
@ManyToOne(fetch = FetchType.LAZY)
private User user;

// 2. 使用 @Query 自定義查詢
@Query("SELECT u FROM User u LEFT JOIN FETCH u.oauthAccounts WHERE u.id = :id")
Optional<User> findByIdWithAccounts(@Param("id") Long id);

// 3. 使用投影減少數據傳輸
public interface UserDto {
    Long getId();
    String getEmail();
    String getName();
}

@Query("SELECT u FROM User u")
List<UserDto> findAllProjected();
```

---

## 備份與恢復

### H2 數據庫備份（開發環境）

```bash
# 在應用運行時，訪問 H2 Console
http://localhost:8080/h2-console

# 或通過 SQL 導出
SCRIPT TO 'backup.sql';
```

### PostgreSQL 備份（生產環境）

```bash
# 備份
pg_dump -U username -d database_name > backup.sql

# 恢復
psql -U username -d database_name < backup.sql
```

---

**最後更新**：2026-04-22  
**狀態**：進行中

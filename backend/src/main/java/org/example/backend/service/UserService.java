package org.example.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.backend.dto.UserDto;
import org.example.backend.model.LoginHistory;
import org.example.backend.model.OAuthAccount;
import org.example.backend.model.User;
import org.example.backend.repository.LoginHistoryRepository;
import org.example.backend.repository.OAuthAccountRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final OAuthAccountRepository oauthAccountRepository;
    private final LoginHistoryRepository loginHistoryRepository;

    /**
     * 依 email 查詢使用者（唯讀）
     */
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * 依 ID 查詢使用者（唯讀）
     */
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * OAuth2 登入核心邏輯：
     * 1. 依 provider + providerUserId 查找已存在的 OAuth 帳戶
     * 2. 若已存在 → 更新使用者姓名/頭像後回傳
     * 3. 若不存在 → 依 email 查找使用者（可能用其他平台登入過）
     * 4. 若 email 也沒有 → 建立全新使用者
     * 5. 最後建立或更新 OAuthAccount 綁定
     */
    public User findOrCreateUser(String email, String name, String picture,
                                  String provider, String providerUserId) {

        // Step 1: 查找已存在的 OAuth 帳戶綁定
        Optional<OAuthAccount> existingAccount =
            oauthAccountRepository.findByProviderAndProviderUserId(provider, providerUserId);

        if (existingAccount.isPresent()) {
            // 帳戶已存在，更新使用者基本資訊
            User user = existingAccount.get().getUser();
            user.setName(name);
            if (picture != null) user.setPicture(picture);
            log.info("既有使用者登入：{} via {}", email, provider);
            return userRepository.save(user);
        }

        // Step 2: 查找相同 email 的使用者（可能用其他平台登入過）
        User user = userRepository.findByEmail(email).orElseGet(() -> {
            // Step 3: 建立全新使用者
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setPicture(picture);
            log.info("建立新使用者：{}", email);
            return userRepository.save(newUser);
        });

        // Step 4: 建立 OAuth 帳戶綁定
        OAuthAccount account = new OAuthAccount();
        account.setUser(user);
        account.setProvider(provider);
        account.setProviderUserId(providerUserId);
        account.setProviderEmail(email);
        oauthAccountRepository.save(account);

        log.info("綁定 OAuth 帳戶：{} -> {} ({})", email, provider, providerUserId);
        return user;
    }

    /**
     * 記錄登入歷史
     */
    public void recordLoginHistory(User user, String provider,
                                    String ipAddress, String userAgent, boolean success) {
        LoginHistory history = new LoginHistory();
        history.setUser(user);
        history.setProvider(provider);
        history.setIpAddress(ipAddress);
        history.setUserAgent(userAgent != null ? userAgent.substring(0, Math.min(userAgent.length(), 500)) : null);
        history.setSuccess(success);
        loginHistoryRepository.save(history);
    }

    /**
     * 取得使用者最近的登入歷史
     */
    @Transactional(readOnly = true)
    public List<LoginHistory> getLoginHistory(Long userId, int limit) {
        return loginHistoryRepository.findByUserIdOrderByLoginTimeDesc(
            userId, PageRequest.of(0, limit));
    }

    /**
     * 取得使用者綁定的所有 OAuth 帳戶
     */
    @Transactional(readOnly = true)
    public List<OAuthAccount> getConnectedAccounts(Long userId) {
        return oauthAccountRepository.findByUserId(userId);
    }

    /**
     * 轉換 User Entity 為 UserDto
     */
    public UserDto toDto(User user) {
        return UserDto.builder()
            .id(user.getId())
            .email(user.getEmail())
            .name(user.getName())
            .picture(user.getPicture())
            .createdAt(user.getCreatedAt())
            .build();
    }
}

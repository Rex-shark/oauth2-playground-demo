package org.example.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.backend.dto.LoginHistoryDto;
import org.example.backend.dto.OAuthAccountDto;
import org.example.backend.dto.UserDto;
import org.example.backend.model.LoginHistory;
import org.example.backend.model.OAuthAccount;
import org.example.backend.model.User;
import org.example.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "使用者 API", description = "使用者資料、帳戶綁定與登入歷史")
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {

    private final UserService userService;

    /**
     * 取得目前登入使用者資訊
     * GET /api/user/me
     */
    @GetMapping("/me")
    @Operation(summary = "取得目前登入使用者")
    public ResponseEntity<UserDto> getCurrentUser() {
        String email = getCurrentEmail();
        return userService.findByEmail(email)
            .map(user -> ResponseEntity.ok(userService.toDto(user)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 取得使用者個人資料
     * GET /api/user/profile
     */
    @GetMapping("/profile")
    @Operation(summary = "取得使用者個人資料")
    public ResponseEntity<UserDto> getProfile() {
        return getCurrentUser();
    }

    /**
     * 取得已綁定的 OAuth 帳戶列表
     * GET /api/user/accounts
     */
    @GetMapping("/accounts")
    @Operation(summary = "取得已綁定的 OAuth 帳戶列表")
    public ResponseEntity<List<OAuthAccountDto>> getConnectedAccounts() {
        String email = getCurrentEmail();
        return userService.findByEmail(email)
            .map(user -> {
                List<OAuthAccountDto> accounts = userService.getConnectedAccounts(user.getId())
                    .stream()
                    .map(this::toAccountDto)
                    .toList();
                return ResponseEntity.ok(accounts);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 取得登入歷史（最近 20 筆）
     * GET /api/user/login-history
     */
    @GetMapping("/login-history")
    @Operation(summary = "取得登入歷史")
    public ResponseEntity<List<LoginHistoryDto>> getLoginHistory(
            @RequestParam(defaultValue = "20") int limit) {
        String email = getCurrentEmail();
        return userService.findByEmail(email)
            .map(user -> {
                List<LoginHistoryDto> history = userService.getLoginHistory(user.getId(), limit)
                    .stream()
                    .map(this::toHistoryDto)
                    .toList();
                return ResponseEntity.ok(history);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 登出（前端清除 JWT 即可，此端點供記錄用）
     * POST /api/user/logout
     */
    @PostMapping("/logout")
    @Operation(summary = "登出（前端清除 JWT）")
    public ResponseEntity<Map<String, String>> logout() {
        String email = getCurrentEmail();
        log.info("使用者登出：{}", email);
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "登出成功"));
    }

    // ======================== 私有工具方法 ========================

    private String getCurrentEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (String) authentication.getPrincipal();
    }

    private OAuthAccountDto toAccountDto(OAuthAccount account) {
        return OAuthAccountDto.builder()
            .id(account.getId())
            .provider(account.getProvider())
            .providerEmail(account.getProviderEmail())
            .createdAt(account.getCreatedAt())
            .build();
    }

    private LoginHistoryDto toHistoryDto(LoginHistory history) {
        return LoginHistoryDto.builder()
            .id(history.getId())
            .provider(history.getProvider())
            .loginTime(history.getLoginTime())
            .ipAddress(history.getIpAddress())
            .success(history.getSuccess())
            .build();
    }
}

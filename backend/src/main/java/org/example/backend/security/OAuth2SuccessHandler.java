package org.example.backend.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.backend.model.User;
import org.example.backend.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;

/**
 * OAuth2 登入成功處理器：
 * 1. 從 OAuth2 取得使用者資訊
 * 2. 建立或更新資料庫中的使用者
 * 3. 產生 JWT Token
 * 4. 重定向至前端 /auth/callback?token=xxx
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final UserService userService;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = token.getPrincipal();
        String provider = token.getAuthorizedClientRegistrationId(); // "google" or "line"

        // 解析提供商的使用者資訊
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email;
        String name;
        String picture;
        String providerUserId;

        if ("google".equals(provider)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            picture = (String) attributes.get("picture");
            providerUserId = (String) attributes.get("sub"); // Google 使用 "sub" 作為唯一ID
        } else if ("line".equals(provider)) {
            email = (String) attributes.getOrDefault("email", "");
            name = (String) attributes.getOrDefault("displayName", "LINE User");
            picture = (String) attributes.getOrDefault("pictureUrl", null);
            providerUserId = (String) attributes.get("userId");
        } else {
            log.warn("不支援的 OAuth2 提供商：{}", provider);
            response.sendRedirect(frontendUrl + "/login?error=unsupported_provider");
            return;
        }

        if (email == null || email.isBlank()) {
            log.warn("OAuth2 使用者沒有 email：provider={}, providerUserId={}", provider, providerUserId);
            response.sendRedirect(frontendUrl + "/login?error=no_email");
            return;
        }

        // 建立或更新使用者
        User user = userService.findOrCreateUser(email, name, picture, provider, providerUserId);

        // 記錄登入歷史
        String ipAddress = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        userService.recordLoginHistory(user, provider, ipAddress, userAgent, true);

        // 產生 JWT Token
        String jwtToken = jwtUtil.generateToken(user.getEmail());

        log.info("OAuth2 登入成功：{} via {}", email, provider);

        // 重定向至前端 callback 頁面，帶上 JWT token
        String redirectUrl = UriComponentsBuilder
            .fromUriString(frontendUrl + "/auth/callback")
            .queryParam("token", jwtToken)
            .build()
            .toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    /**
     * 取得客戶端真實 IP（考慮反向代理）
     */
    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

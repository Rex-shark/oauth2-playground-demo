package org.example.backend.config;

import org.example.backend.security.JwtAuthenticationFilter;
import org.example.backend.security.OAuth2SuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.PrintWriter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OAuth2SuccessHandler oauth2SuccessHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 停用 CSRF（JWT 無狀態，不需要）
            .csrf(AbstractHttpConfigurer::disable)
            // Session：OAuth2 流程需要短暫的 Session 存放 state
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )
            // CORS 使用 CorsConfig 的設定
            .cors(cors -> cors.configure(http))
            // 請求授權設定
            .authorizeHttpRequests(authz -> authz
                // 公開端點
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/api/public/**",
                    "/oauth2/**",
                    "/login/oauth2/**",
                    "/error"
                ).permitAll()
                // 其他請求需要認證
                .anyRequest().authenticated()
            )
            // OAuth2 登入設定
            .oauth2Login(oauth2 -> oauth2
                .successHandler(oauth2SuccessHandler)
                .failureUrl("http://localhost:5173/login?error=oauth2_failed")
            )
            // 未認證時回傳 401 JSON，而不是 redirect 到 /login（避免 SPA 被帶到後端頁面）
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    // 對 API 請求回傳 401 JSON，不做 redirect
                    response.setStatus(401);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.setCharacterEncoding("UTF-8");
                    PrintWriter writer = response.getWriter();
                    writer.write("{\"error\":\"Unauthorized\",\"message\":\"請先登入\"}");
                    writer.flush();
                })
            )
            // JWT Filter 在 UsernamePasswordAuthenticationFilter 之前執行
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}

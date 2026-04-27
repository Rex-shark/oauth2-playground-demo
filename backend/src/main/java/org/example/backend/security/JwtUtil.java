package org.example.backend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400000}")
    private long jwtExpiration; // 預設 24 小時（毫秒）

    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshExpiration; // 預設 7 天（毫秒）

    /**
     * 取得簽名金鑰
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = decodeSecretKey(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private byte[] decodeSecretKey(String secret) {
        try {
            byte[] decoded = Decoders.BASE64.decode(secret);
            if (decoded.length >= 32) {
                return decoded;
            }
            log.warn("JWT secret decoded from Base64 is shorter than 32 bytes, falling back to raw string bytes");
        } catch (IllegalArgumentException e) {
            log.debug("JWT secret is not valid Base64, using raw string bytes");
        }

        byte[] rawBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (rawBytes.length < 32) {
            throw new IllegalStateException("JWT secret must be at least 32 bytes when using a plain string");
        }
        return rawBytes;
    }

    /**
     * 依 email 產生 JWT Access Token
     */
    public String generateToken(String email) {
        return Jwts.builder()
            .subject(email)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
            .signWith(getSigningKey())
            .compact();
    }

    /**
     * 依 email 產生 JWT Refresh Token
     */
    public String generateRefreshToken(String email) {
        return Jwts.builder()
            .subject(email)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
            .signWith(getSigningKey())
            .compact();
    }

    /**
     * 從 Token 中取得 email（subject）
     */
    public String getEmailFromToken(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * 驗證 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token 已過期: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token 不支援: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT token 格式錯誤: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT 簽名驗證失敗: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT token 為空: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 解析 Claims
     */
    private Claims getClaims(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }
}

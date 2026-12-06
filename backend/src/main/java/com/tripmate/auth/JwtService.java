package com.tripmate.auth;

import com.tripmate.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT服务类
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    /**
     * 获取签名密钥
     *
     * @return 签名密钥
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成JWT令牌
     *
     * @param userId 用户ID
     */
    public String generateToken(Long userId) {
        // 计算过期时间
        long expirationMs = jwtProperties.getExpirationHours() * 60 * 60 * 1000L;
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expirationMs);
        // 构建JWT令牌
        return Jwts.builder()
                // 设置JWT令牌的主题为用户ID
                .subject(String.valueOf(userId))
                // 设置签发时间
                .issuedAt(now)
                // 设置过期时间
                .expiration(expiration)
                // 使用HMAC-SHA256算法进行签名
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                // 生成JWT令牌
                .compact();
    }

    /**
     * 解析和验证JWT令牌
     *
     * @param token JWT令牌
     * @return JWT声明
     */
    public Claims parseAndValidate(String token) {
        // 创建JWT解析器
        return Jwts.parser()
                // 设置签名密钥
                .verifyWith(getSigningKey())
                // 构建解析器
                .build()
                // 解析JWT令牌
                .parseSignedClaims(token)
                // 获取JWT声明
                .getPayload();
    }

    /**
     * 验证JWT令牌
     *
     * @param token JWT令牌
     * @return 是否验证通过
     */
    public boolean validateToken(String token) {
        try {
            parseAndValidate(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从JWT令牌中提取用户ID
     *
     * @param token JWT令牌
     * @return 用户ID
     */
    public Long extractUserId(String token) {
        Claims claims = parseAndValidate(token);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * 获取JWT令牌的过期时间（秒）
     *
     * @return 过期时间（秒）
     */
    public long getExpirationSeconds() {
        return jwtProperties.getExpirationHours() * 60 * 60L;
    }
}
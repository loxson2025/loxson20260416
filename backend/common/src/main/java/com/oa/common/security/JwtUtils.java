package com.oa.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Base64;

/**
 * JWT 工具类
 */
@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    /**
     * 生成 JWT 令牌
     * @param subject 令牌主题（通常是用户ID）
     * @return JWT 令牌
     */
    public String generateToken(String subject) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + expiration * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", subject);
        claims.put("iat", now);
        claims.put("exp", expireDate);

        // 使用Base64编码密钥
        byte[] keyBytes = secret.getBytes();

        return Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, keyBytes)
                .compact();
    }

    /**
     * 生成刷新令牌
     * @param subject 令牌主题（通常是用户ID）
     * @return 刷新令牌
     */
    public String generateRefreshToken(String subject) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + refreshExpiration * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", subject);
        claims.put("iat", now);
        claims.put("exp", expireDate);

        // 使用Base64编码密钥
        byte[] keyBytes = secret.getBytes();

        return Jwts.builder()
                .setClaims(claims)
                .signWith(SignatureAlgorithm.HS512, keyBytes)
                .compact();
    }

    /**
     * 解析 JWT 令牌
     * @param token JWT 令牌
     * @return 令牌中的声明
     */
    public Claims parseToken(String token) {
        try {
            // 使用Base64编码密钥
            byte[] keyBytes = secret.getBytes();

            return Jwts.parser()
                    .setSigningKey(keyBytes)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析 JWT 令牌失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从令牌中获取主题（用户ID）
     * @param token JWT 令牌
     * @return 用户ID
     */
    public String getSubject(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 检查令牌是否过期
     * @param token JWT 令牌
     * @return 是否过期
     */
    public boolean isExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return true;
        }
        return claims.getExpiration().before(new Date());
    }
}

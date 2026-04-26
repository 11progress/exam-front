package com.example.examplatform.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    // 密钥（生产环境放到配置文件里）
    private static final String SECRET = "exam-platform-secret-key-2024-very-long-string";
    private static final long EXPIRATION = 1000 * 60 * 60 * 24; // 24小时

    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());

    // 生成Token
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(key)
                .compact();
    }

    // 解析用户名
    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    // 解析角色
    public String getRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // 验证Token
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
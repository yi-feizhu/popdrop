package com.popdrop.framework.security;

import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 签发与解析。C 端 role=user，后台 role=admin。
 */
@Component
public class JwtUtil {

    private final JwtProperties properties;

    public JwtUtil(JwtProperties properties) {
        this.properties = properties;
    }

    public String createUserToken(Long userId, String username) {
        return createToken(userId, username, "user", properties.getExpireMinutes());
    }

    public String createAdminToken(Long adminId, String username) {
        return createToken(adminId, username, "admin", properties.getAdminExpireMinutes());
    }

    public long getUserExpireSeconds() {
        return properties.getExpireMinutes() * 60;
    }

    public LoginUser parse(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            String role = claims.get("role", String.class);
            if (role == null) {
                throw new BizException(ResultCode.UNAUTHORIZED);
            }
            return new LoginUser(
                    Long.valueOf(claims.getSubject()),
                    claims.get("username", String.class),
                    role
            );
        } catch (BizException e) {
            throw e;
        } catch (JwtException | IllegalArgumentException e) {
            throw new BizException(ResultCode.UNAUTHORIZED, "Token 无效或已过期");
        }
    }

    private String createToken(Long userId, String username, String role, long expireMinutes) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireMinutes * 60 * 1000);
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .setIssuer(properties.getIssuer())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .setId(UUID.randomUUID().toString().replace("-", ""))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    private SecretKey key() {
        String secret = properties.getSecret();
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("popdrop.jwt.secret 未配置或长度不足 32 字符");
        }
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}

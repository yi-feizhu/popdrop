package com.popdrop.framework.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置。secret 必须通过环境变量 POPDROP_JWT_SECRET 注入，长度不少于 32 字符。
 */
@Data
@Component
@ConfigurationProperties(prefix = "popdrop.jwt")
public class JwtProperties {

    private String secret;
    private long expireMinutes = 120;
    private long adminExpireMinutes = 60;
    private String issuer = "popdrop";
}

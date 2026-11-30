package com.popdrop.gateway.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 网关 JWT 配置，secret 必须与 user 服务保持一致
 */
@Data
@Component
@ConfigurationProperties(prefix = "popdrop.jwt")
public class GatewayJwtProperties {

    /**
     * HS256 密钥，与 user 服务使用同一个 POPDROP_JWT_SECRET，长度不少于 32 字符
     */
    private String secret;

    /**
     * 签发方，预留用于校验 iss
     */
    private String issuer = "popdrop";

    /**
     * 启动时校验密钥，避免密钥缺失时带病启动、后续所有鉴权请求失败
     */
    @PostConstruct
    public void validate() {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("popdrop.jwt.secret 未配置或长度不足 32 字符");
        }
    }
}

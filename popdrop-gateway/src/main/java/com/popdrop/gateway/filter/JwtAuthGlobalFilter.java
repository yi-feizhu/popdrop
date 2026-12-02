package com.popdrop.gateway.filter;

import com.popdrop.gateway.config.GatewayJwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 网关鉴权全局过滤器
 * <p>
 * 负责校验 C 端 JWT，并把用户身份注入下游请求头；同时剥离客户端伪造的身份头。
 */
@Component
@RequiredArgsConstructor
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";
    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    /**
     * 免登录路径：注册、登录、商品浏览、商品图片、健康检查
     */
    private static final List<String> WHITE_LIST = List.of(
            "/api/user/register",
            "/api/user/login",
            "/api/product/**",
            "/api/drop/**",
            "/images/**",
            "/actuator/**"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private final GatewayJwtProperties jwtProperties;

    /**
     * 全局过滤：白名单直接放行，其余请求校验 JWT 后再转发
     *
     * @param exchange 当前请求上下文
     * @param chain    过滤器链
     * @return 响应完成信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 无论什么路径都先移除客户端伪造的身份头，下游只信任网关注入的值
        ServerHttpRequest.Builder requestBuilder = request.mutate()
                .headers(headers -> {
                    headers.remove(USER_ID_HEADER);
                    headers.remove(USER_ROLE_HEADER);
                });

        if (isWhiteList(path)) {
            return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
        }

        String authorization = request.getHeaders().getFirst(AUTH_HEADER);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return writeError(exchange, HttpStatus.UNAUTHORIZED, "A0002", "未登录或 Token 失效");
        }

        try {
            Claims claims = parseToken(authorization.substring(BEARER_PREFIX.length()));
            String role = claims.get("role", String.class);
            if (role == null) {
                return writeError(exchange, HttpStatus.UNAUTHORIZED, "A0002", "未登录或 Token 失效");
            }
            // 当前网关只暴露 C 端接口，后台 token 不允许访问
            if (!"user".equals(role)) {
                return writeError(exchange, HttpStatus.FORBIDDEN, "A0003", "无权限");
            }
            requestBuilder.header(USER_ID_HEADER, claims.getSubject())
                    .header(USER_ROLE_HEADER, role);
            return chain.filter(exchange.mutate().request(requestBuilder.build()).build());
        } catch (JwtException | IllegalArgumentException e) {
            return writeError(exchange, HttpStatus.UNAUTHORIZED, "A0002", "Token 无效或已过期");
        }
    }

    /**
     * 判断路径是否免鉴权
     *
     * @param path 请求路径
     * @return 是否在白名单内
     */
    private boolean isWhiteList(String path) {
        return WHITE_LIST.stream().anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    /**
     * 解析并校验 JWT，签名或过期时间不合法会抛出异常
     *
     * @param token 去掉 Bearer 前缀后的令牌
     * @return JWT 载荷
     */
    private Claims parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 输出统一格式的错误响应
     *
     * @param exchange 当前请求上下文
     * @param status   HTTP 状态码
     * @param code     业务错误码
     * @param message  错误提示
     * @return 响应完成信号
     */
    private Mono<Void> writeError(ServerWebExchange exchange, HttpStatus status, String code, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String requestId = exchange.getRequest().getHeaders().getFirst(REQUEST_ID_HEADER);
        String body = String.format(
                "{\"code\":\"%s\",\"message\":\"%s\",\"data\":null,\"requestId\":\"%s\"}",
                code, message, requestId == null ? "" : requestId);
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    /**
     * 过滤器顺序：请求 ID 过滤器之后执行
     *
     * @return 顺序值
     */
    @Override
    public int getOrder() {
        return -100;
    }
}

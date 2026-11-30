package com.popdrop.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * 请求 ID 全局过滤器
 * <p>
 * 客户端未带 X-Request-Id 时生成 16 位 ID，并同时写入转发请求与响应头，
 * 保证网关与下游服务的日志可以用同一个 ID 串联。
 */
@Component
public class RequestIdGlobalFilter implements GlobalFilter, Ordered {

    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    /**
     * 生成或透传请求 ID
     *
     * @param exchange 当前请求上下文
     * @param chain    过滤器链
     * @return 响应完成信号
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestId = exchange.getRequest().getHeaders().getFirst(REQUEST_ID_HEADER);
        if (!StringUtils.hasText(requestId)) {
            requestId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        }
        final String currentRequestId = requestId;

        ServerHttpRequest request = exchange.getRequest().mutate()
                .header(REQUEST_ID_HEADER, currentRequestId)
                .build();

        // 在响应提交前写入，覆盖下游可能返回的同名头，避免出现重复值
        exchange.getResponse().beforeCommit(() -> {
            exchange.getResponse().getHeaders().set(REQUEST_ID_HEADER, currentRequestId);
            return Mono.empty();
        });

        return chain.filter(exchange.mutate().request(request).build());
    }

    /**
     * 过滤器顺序：先于鉴权过滤器执行
     *
     * @return 顺序值
     */
    @Override
    public int getOrder() {
        return -200;
    }
}

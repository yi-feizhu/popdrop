package com.popdrop.framework.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.popdrop.framework.common.result.Result;
import com.popdrop.framework.common.result.ResultCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 内部接口统一鉴权：/internal/** 必须携带与 POPDROP_INTERNAL_TOKEN 一致的请求头。
 * 网关不对外暴露该前缀。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class InternalAuthFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-Internal-Token";
    private static final String PREFIX = "/internal";

    private final ObjectMapper objectMapper;

    @Value("${popdrop.internal.token:}")
    private String internalToken;

    public InternalAuthFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith(PREFIX);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String actual = request.getHeader(HEADER);
        if (internalToken == null || internalToken.isBlank() || !internalToken.equals(actual)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(objectMapper.writeValueAsString(
                    Result.fail(ResultCode.FORBIDDEN.getCode(), "内部接口鉴权失败")));
            return;
        }
        filterChain.doFilter(request, response);
    }
}

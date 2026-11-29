package com.popdrop.framework.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.Result;
import com.popdrop.framework.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * C 端 JWT 拦截器：解析 Bearer token，校验 role=user，写入 UserContext。
 */
@Component
public class UserAuthInterceptor implements HandlerInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public UserAuthInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            writeUnauthorized(response, ResultCode.UNAUTHORIZED.getMessage());
            return false;
        }
        try {
            LoginUser loginUser = jwtUtil.parse(authorization.substring(BEARER_PREFIX.length()));
            if (!"user".equals(loginUser.getRole())) {
                writeUnauthorized(response, "请使用 C 端账号登录");
                return false;
            }
            UserContext.set(loginUser);
            return true;
        } catch (BizException e) {
            writeUnauthorized(response, e.getMessage());
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(
                Result.fail(ResultCode.UNAUTHORIZED.getCode(), message)));
    }
}

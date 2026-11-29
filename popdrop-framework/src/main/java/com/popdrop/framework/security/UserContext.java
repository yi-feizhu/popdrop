package com.popdrop.framework.security;

import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;

/**
 * 服务内第二道鉴权：从 JWT 解析出的用户写入 ThreadLocal，请求结束清理。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser loginUser = HOLDER.get();
        if (loginUser == null) {
            throw new BizException(ResultCode.UNAUTHORIZED);
        }
        return loginUser;
    }

    public static void clear() {
        HOLDER.remove();
    }
}

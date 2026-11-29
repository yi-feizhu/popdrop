package com.popdrop.framework.common.context;

import java.util.UUID;

/**
 * 请求级上下文，保存 X-Request-Id，供响应体回写。
 */
public final class RequestContext {

    private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();

    private RequestContext() {
    }

    public static void setRequestId(String requestId) {
        REQUEST_ID.set(requestId);
    }

    public static String getRequestId() {
        String requestId = REQUEST_ID.get();
        if (requestId == null || requestId.isBlank()) {
            return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        }
        return requestId;
    }

    public static void clear() {
        REQUEST_ID.remove();
    }
}

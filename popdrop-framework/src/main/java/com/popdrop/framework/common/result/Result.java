package com.popdrop.framework.common.result;

import com.popdrop.framework.common.context.RequestContext;
import lombok.Getter;

/**
 * 统一响应结构。
 *
 * @param <T> 业务数据类型
 */
@Getter
public class Result<T> {

    private final String code;
    private final String message;
    private final T data;
    private final String requestId;

    private Result(String code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.requestId = RequestContext.getRequestId();
    }

    public static <T> Result<T> success() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> fail(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    public static <T> Result<T> fail(String code, String message) {
        return new Result<>(code, message, null);
    }
}

package com.popdrop.framework.common.exception;

import com.popdrop.framework.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常。业务失败默认返回 HTTP 200，由 code 区分。
 */
@Getter
public class BizException extends RuntimeException {

    private final String code;

    public BizException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BizException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }
}

package com.popdrop.framework.common.result;

import lombok.Getter;

/**
 * 统一错误码。业务失败返回 HTTP 200，通过 code 区分；5xx 仅用于服务端异常。
 */
@Getter
public enum ResultCode {

    SUCCESS("0", "success"),
    PARAM_ERROR("A0001", "参数校验失败"),
    UNAUTHORIZED("A0002", "未登录或 Token 失效"),
    FORBIDDEN("A0003", "无权限"),
    DUPLICATE_SUBMIT("A0004", "重复提交，请稍后再试"),

    USER_NOT_FOUND("A0101", "用户不存在"),
    LOGIN_ERROR("A0102", "账号或密码错误"),
    USER_EXISTS("A0103", "用户已存在"),

    PRODUCT_NOT_FOUND("A0201", "商品不存在"),

    DROP_EVENT_NOT_FOUND("A0301", "发售场次不存在"),
    DROP_NOT_STARTED("A0302", "场次未开始"),
    ENTRY_DUPLICATE("A0306", "重复报名"),
    ENTRY_CLOSED("A0307", "报名已截止"),

    SYSTEM_BUSY("B0001", "系统繁忙，请稍后重试"),
    DB_ERROR("B0101", "数据库异常"),
    CACHE_ERROR("B0201", "缓存异常"),
    MQ_ERROR("B0301", "消息发送失败"),
    DOWNSTREAM_ERROR("B0401", "下游服务不可用");

    private final String code;
    private final String message;

    ResultCode(String code, String message) {
        this.code = code;
        this.message = message;
    }
}

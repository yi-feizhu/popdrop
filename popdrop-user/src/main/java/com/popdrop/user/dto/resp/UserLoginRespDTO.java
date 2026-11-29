package com.popdrop.user.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

/**
 * 用户登录返回参数实体
 */
@Data
@Builder
@Schema(description = "用户登录返回实体")
public class UserLoginRespDTO {

    /**
     * JWT 访问令牌，后续请求放在 Authorization: Bearer 中
     */
    @Schema(description = "JWT 访问令牌")
    private String accessToken;

    /**
     * 令牌类型，固定为 Bearer
     */
    @Schema(description = "令牌类型，固定 Bearer", example = "Bearer")
    private String tokenType;

    /**
     * 令牌有效期，单位秒
     */
    @Schema(description = "令牌有效期，单位秒", example = "7200")
    private long expiresIn;

    /**
     * 登录用户信息
     */
    @Schema(description = "登录用户信息")
    private UserRespDTO user;
}

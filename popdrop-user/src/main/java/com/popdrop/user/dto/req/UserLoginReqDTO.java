package com.popdrop.user.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录接口请求参数实体
 */
@Data
@Schema(description = "用户登录参数")
public class UserLoginReqDTO {

    /**
     * 登录账号，支持用户名或手机号
     */
    @NotBlank(message = "账号不能为空")
    @Schema(description = "登录账号，支持用户名或手机号",
            example = "demo",
            required = true)
    private String account;

    /**
     * 登录密码，明文传输，服务端使用 BCrypt 校验
     */
    @NotBlank(message = "密码不能为空")
    @Schema(description = "登录密码",
            example = "Demo@123456",
            required = true)
    private String password;
}

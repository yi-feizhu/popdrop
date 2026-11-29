package com.popdrop.user.dto.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册接口请求参数实体
 */
@Data
@Schema(description = "用户注册参数")
public class UserRegisterReqDTO {

    /**
     * 用户名，3-32 位字母、数字或下划线
     */
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,32}$", message = "用户名需为 3-32 位字母、数字或下划线")
    @Schema(description = "用户名，3-32 位字母、数字或下划线",
            example = "demo",
            required = true)
    private String username;

    /**
     * 手机号，11 位大陆手机号
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号，11 位大陆手机号",
            example = "13800138000",
            required = true)
    private String phone;

    /**
     * 登录密码，6-32 位，入库前使用 BCrypt 加密
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需为 6-32 位")
    @Schema(description = "登录密码，6-32 位",
            example = "Demo@123456",
            required = true)
    private String password;

    /**
     * 昵称，最长 32 个字符，不填时默认为「潮玩玩家」
     */
    @Size(max = 32, message = "昵称不能超过 32 个字符")
    @Schema(description = "昵称，最长 32 个字符，不填默认「潮玩玩家」",
            example = "潮玩玩家")
    private String nickname;
}

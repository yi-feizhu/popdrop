package com.popdrop.user.controller;

import com.popdrop.framework.common.result.Result;
import com.popdrop.user.dto.req.UserLoginReqDTO;
import com.popdrop.user.dto.req.UserRegisterReqDTO;
import com.popdrop.user.dto.resp.UserLoginRespDTO;
import com.popdrop.user.dto.resp.UserRespDTO;
import com.popdrop.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制层
 */
@Tag(name = "认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 用户注册
     * @param requestParam 注册请求参数
     * @return 注册成功后的用户信息
     */
    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<UserRespDTO> register(@Valid @RequestBody UserRegisterReqDTO requestParam) {
        return Result.success(userService.register(requestParam));
    }

    /**
     * 用户登录，支持用户名或手机号
     * @param requestParam 登录请求参数
     * @return 访问令牌与用户信息
     */
    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<UserLoginRespDTO> login(@Valid @RequestBody UserLoginReqDTO requestParam) {
        return Result.success(userService.login(requestParam));
    }
}

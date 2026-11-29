package com.popdrop.user.controller;

import com.popdrop.framework.common.result.Result;
import com.popdrop.framework.security.UserContext;
import com.popdrop.user.dto.resp.UserRespDTO;
import com.popdrop.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制层
 */
@Tag(name = "用户")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 查询当前登录用户信息
     *
     * @return 当前用户信息
     */
    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public Result<UserRespDTO> me() {
        // 用户 ID 由 UserAuthInterceptor 解析 JWT 后写入上下文，属于可信来源，不接收前端传参
        Long userId = UserContext.require().getUserId();
        return Result.success(userService.findUserById(userId));
    }
}

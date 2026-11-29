package com.popdrop.user.controller;

import com.popdrop.framework.common.result.Result;
import com.popdrop.framework.security.UserContext;
import com.popdrop.user.service.UserService;
import com.popdrop.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户")
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "当前用户信息")
    @GetMapping("/me")
    public Result<UserVO> me() {
        Long userId = UserContext.require().getUserId();
        return Result.success(userService.getById(userId));
    }
}

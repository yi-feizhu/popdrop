package com.popdrop.framework.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录用户。
 */
@Data
@AllArgsConstructor
public class LoginUser {

    private Long userId;
    private String username;
    private String role;
}

package com.popdrop.user.service;

import com.popdrop.user.dto.LoginRequest;
import com.popdrop.user.dto.RegisterRequest;
import com.popdrop.user.vo.LoginVO;
import com.popdrop.user.vo.UserVO;

public interface UserService {

    UserVO register(RegisterRequest request);

    LoginVO login(LoginRequest request);

    UserVO getById(Long userId);
}

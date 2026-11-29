package com.popdrop.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;
import com.popdrop.framework.security.JwtUtil;
import com.popdrop.user.dto.LoginRequest;
import com.popdrop.user.dto.RegisterRequest;
import com.popdrop.user.entity.User;
import com.popdrop.user.mapper.UserMapper;
import com.popdrop.user.service.UserService;
import com.popdrop.user.vo.LoginVO;
import com.popdrop.user.vo.UserVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserVO register(RegisterRequest request) {
        Long usernameCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (usernameCount != null && usernameCount > 0) {
            throw new BizException(ResultCode.USER_EXISTS, "用户名已存在");
        }
        Long phoneCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, request.getPhone()));
        if (phoneCount != null && phoneCount > 0) {
            throw new BizException(ResultCode.USER_EXISTS, "手机号已注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : "潮玩玩家");
        user.setAvatarUrl("");
        user.setMemberLevel(1);
        user.setMemberTitle("新手玩家");
        user.setStatus(1);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BizException(ResultCode.USER_EXISTS, "用户名或手机号已存在");
        }
        return UserVO.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .and(wrapper -> wrapper
                        .eq(User::getUsername, request.getAccount())
                        .or()
                        .eq(User::getPhone, request.getAccount())));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BizException(ResultCode.LOGIN_ERROR);
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        String token = jwtUtil.createUserToken(user.getId(), user.getUsername());
        return LoginVO.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getUserExpireSeconds())
                .user(UserVO.from(user))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserVO getById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        return UserVO.from(user);
    }
}

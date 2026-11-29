package com.popdrop.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.popdrop.framework.common.exception.BizException;
import com.popdrop.framework.common.result.ResultCode;
import com.popdrop.framework.security.JwtUtil;
import com.popdrop.user.dao.entity.UserDO;
import com.popdrop.user.dao.mapper.UserMapper;
import com.popdrop.user.dto.req.UserLoginReqDTO;
import com.popdrop.user.dto.req.UserRegisterReqDTO;
import com.popdrop.user.dto.resp.UserLoginRespDTO;
import com.popdrop.user.dto.resp.UserRespDTO;
import com.popdrop.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 用户业务逻辑实现层
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDO> implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册
     * @param requestParam 注册请求参数
     * @return 注册成功后的用户信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserRespDTO register(UserRegisterReqDTO requestParam) {
        // 先查重是为了给出明确提示；并发场景下仍由唯一索引兜底，见下方 catch
        // 用户名查重
        if (lambdaQuery().eq(UserDO::getUsername, requestParam.getUsername()).exists()) {
            throw new BizException(ResultCode.USER_EXISTS, "用户名已存在");
        }
        // 手机号查重
        if (lambdaQuery().eq(UserDO::getPhone, requestParam.getPhone()).exists()) {
            throw new BizException(ResultCode.USER_EXISTS, "手机号已注册");
        }

        UserDO userDO = UserDO.builder()
                .username(requestParam.getUsername())
                .phone(requestParam.getPhone())
                // 密码只保存 BCrypt 摘要，任何日志与响应都不得出现明文
                .passwordHash(passwordEncoder.encode(requestParam.getPassword()))
                .nickname(StringUtils.hasText(requestParam.getNickname()) ? requestParam.getNickname() : "潮玩玩家")
                .avatarUrl("")
                .memberLevel(1)
                .memberTitle("新手玩家")
                .status(1)
                .build();
        try {
            userMapper.insert(userDO);
        } catch (DuplicateKeyException e) {
            // 两次查重之间可能有并发注册插入成功，这里靠 uk_username / uk_phone 捕获并转成业务错误
            throw new BizException(ResultCode.USER_EXISTS, "用户名或手机号已存在");
        }
        UserRespDTO respDTO = new UserRespDTO();
        BeanUtils.copyProperties(userDO, respDTO);
        return respDTO;
    }

    /**
     * 用户登录，支持用户名或手机号
     *
     * @param requestParam 登录请求参数
     * @return 访问令牌与用户信息
     */
    @Override
    @Transactional(readOnly = true)
    public UserLoginRespDTO login(UserLoginReqDTO requestParam) {
        UserDO userDO = userMapper.selectOne(new LambdaQueryWrapper<UserDO>()
                .and(wrapper -> wrapper
                        .eq(UserDO::getUsername, requestParam.getAccount())
                        .or()
                        .eq(UserDO::getPhone, requestParam.getAccount())));
        // 账号不存在与密码错误返回同一错误码，避免被用于枚举已注册账号
        if (userDO == null || !passwordEncoder.matches(requestParam.getPassword(), userDO.getPasswordHash())) {
            throw new BizException(ResultCode.LOGIN_ERROR);
        }
        // 密码校验通过后再校验状态，避免向未认证请求泄露账号状态
        if (userDO.getStatus() == null || userDO.getStatus() != 1) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        String token = jwtUtil.createUserToken(userDO.getId(), userDO.getUsername());
        UserRespDTO userRespDTO = new UserRespDTO();
        BeanUtils.copyProperties(userDO, userRespDTO);
        return UserLoginRespDTO.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getUserExpireSeconds())
                .user(userRespDTO)
                .build();
    }

    /**
     * 根据用户 ID 查询用户信息
     *
     * @param userId 用户 ID
     * @return 用户信息
     */
    @Override
    @Transactional(readOnly = true)
    public UserRespDTO findUserById(Long userId) {
        UserDO userDO = userMapper.selectById(userId);
        if (userDO == null) {
            throw new BizException(ResultCode.USER_NOT_FOUND);
        }
        UserRespDTO respDTO = new UserRespDTO();
        BeanUtils.copyProperties(userDO, respDTO);
        return respDTO;
    }
}

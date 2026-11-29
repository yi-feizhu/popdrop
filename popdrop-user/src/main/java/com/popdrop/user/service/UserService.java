package com.popdrop.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.popdrop.user.dao.entity.UserDO;
import com.popdrop.user.dto.req.UserLoginReqDTO;
import com.popdrop.user.dto.req.UserRegisterReqDTO;
import com.popdrop.user.dto.resp.UserLoginRespDTO;
import com.popdrop.user.dto.resp.UserRespDTO;

/**
 * 用户业务逻辑层
 */
public interface UserService extends IService<UserDO> {

    /**
     * 用户注册
     * @param requestParam 注册请求参数
     * @return 注册成功后的用户信息
     */
    UserRespDTO register(UserRegisterReqDTO requestParam);

    /**
     * 用户登录，支持用户名或手机号
     * @param requestParam 登录请求参数
     * @return 访问令牌与用户信息
     */
    UserLoginRespDTO login(UserLoginReqDTO requestParam);

    /**
     * 根据用户 ID 查询用户信息
     * @param userId 用户 ID
     * @return 用户信息
     */
    UserRespDTO findUserById(Long userId);
}

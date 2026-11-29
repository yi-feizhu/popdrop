package com.popdrop.user.dao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户数据库持久层实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("t_user")
public class UserDO {

    /**
     * 用户 ID，数据库自增主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名，3-32 位字母、数字或下划线，全局唯一
     */
    private String username;

    /**
     * 手机号，11 位大陆手机号，全局唯一，可作为登录账号
     */
    private String phone;

    /**
     * BCrypt 加密后的密码，禁止明文存储
     */
    private String passwordHash;

    /**
     * 昵称，注册时未填写则默认为「潮玩玩家」
     */
    private String nickname;

    /**
     * 头像地址，注册时默认为空串
     */
    private String avatarUrl;

    /**
     * 会员等级，注册默认 1
     */
    private Integer memberLevel;

    /**
     * 会员称号，注册默认「新手玩家」
     */
    private String memberTitle;

    /**
     * 账号状态：1 正常、0 禁用，登录时校验
     */
    private Integer status;

    /**
     * 创建时间，由数据库默认值维护
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间，由数据库 ON UPDATE 维护
     */
    private LocalDateTime updatedAt;
}

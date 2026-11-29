package com.popdrop.user.dto.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户信息返回参数实体
 */
@Data
@Schema(description = "用户信息返回实体")
public class UserRespDTO {

    /**
     * 用户 ID
     */
    @Schema(description = "用户 ID", example = "1")
    private Long id;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "demo")
    private String username;

    /**
     * 手机号
     */
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    /**
     * 昵称
     */
    @Schema(description = "昵称", example = "潮玩玩家")
    private String nickname;

    /**
     * 头像地址
     */
    @Schema(description = "头像地址")
    private String avatarUrl;

    /**
     * 会员等级
     */
    @Schema(description = "会员等级", example = "1")
    private Integer memberLevel;

    /**
     * 会员称号
     */
    @Schema(description = "会员称号", example = "新手玩家")
    private String memberTitle;
}

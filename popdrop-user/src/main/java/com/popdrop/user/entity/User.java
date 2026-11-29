package com.popdrop.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String phone;
    private String passwordHash;
    private String nickname;
    private String avatarUrl;
    private Integer memberLevel;
    private String memberTitle;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

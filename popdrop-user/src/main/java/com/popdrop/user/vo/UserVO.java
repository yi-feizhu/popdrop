package com.popdrop.user.vo;

import com.popdrop.user.entity.User;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserVO {

    private Long id;
    private String username;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private Integer memberLevel;
    private String memberTitle;

    public static UserVO from(User user) {
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .memberLevel(user.getMemberLevel())
                .memberTitle(user.getMemberTitle())
                .build();
    }
}

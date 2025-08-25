package Tourmate.accompany.dto;

import Tourmate.accompany.domain.User;
import lombok.Getter;

@Getter
public class UserResponse {
    private Long userId;
    private String nickname;

    public UserResponse(User user){
        this.userId = user.getUserId();
        this.nickname = user.getNickname();
    }
}

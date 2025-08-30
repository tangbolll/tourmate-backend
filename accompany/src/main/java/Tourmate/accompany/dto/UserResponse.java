package Tourmate.accompany.dto;

import Tourmate.accompany.domain.User;
import lombok.Getter;

import java.util.List;

@Getter
public class UserResponse {
    private Long userId;
    private String nickname;
    private String gender;
    private Long age;
    private List<String> tags;

    public UserResponse(User user){
        this.userId = user.getUserId();
        this.nickname = user.getNickname();
        this.gender = user.getGender();
        this.age = user.getAge();
        this.tags = user.getTags();
    }
}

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
    private String profileImage; // Added

    public UserResponse(User user){
        this.userId = user.getUserId();
        this.nickname = user.getNickname();
        this.gender = user.getGender();
        this.age = user.getAge();
        this.tags = user.getTags();
        this.profileImage = user.getProfileImage(); // Added
    }

    public UserResponse(Long userId, String nickname, String gender, Long age, List<String> tags, String profileImage) {
        this.userId = userId;
        this.nickname = nickname;
        this.gender = gender;
        this.age = age;
        this.tags = tags;
        this.profileImage = profileImage;
    }
}

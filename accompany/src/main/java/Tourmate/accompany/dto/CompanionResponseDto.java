package Tourmate.accompany.dto;

import Tourmate.accompany.domain.User;
import lombok.Getter;

import java.util.List;

@Getter
public class CompanionResponseDto {

    private final Long userId;
    private final String nickname;
    private final String gender;
    private final Long age;
    private List<String> tags;
    private final String profileImage;
    private boolean owner ;
    // 필요한 다른 정보가 있다면 추가 가능

    public CompanionResponseDto(User user, Long ownerId) {
        this.userId = user.getUserId();
        this.nickname = user.getNickname();
        this.gender = user.getGender();
        this.age = user.getAge();
        this.tags = user.getTags();
        this.profileImage = user.getProfileImage();
        this.owner  = user.getUserId().equals(ownerId);
    }

    public CompanionResponseDto(User user) {
        this.userId = user.getUserId();
        this.nickname = user.getNickname();
        this.gender = user.getGender();
        this.age = user.getAge();
        this.tags = user.getTags();
        this.profileImage = user.getProfileImage();
        this.owner = false; // 검색결과에선 구분 불필요하니까 기본값
    }
}
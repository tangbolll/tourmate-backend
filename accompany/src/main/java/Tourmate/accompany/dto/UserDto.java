package Tourmate.accompany.dto;

import Tourmate.accompany.domain.User;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class UserDto {

    private Long userId;
    private String nickname;
    private String profileImage;
    private String email;
    private String firstname; // 추가
    private String lastname;  // 추가
    private String phoneNumber; // 추가
    private String gender;
    private LocalDate dob;
    private Long age;
    private List<String> tags;
    private List<String> preference;
    private String travelStyle;

    // 이외에 필요한 필드를 추가할 수 있습니다.

    // 생성자나 from 메서드를 통해 엔티티를 DTO로 변환
    public static UserDto from(User user) {
        UserDto dto = new UserDto();
        dto.setUserId(user.getUserId());
        dto.setNickname(user.getNickname());
        dto.setProfileImage(user.getProfileImage());
        dto.setEmail(user.getEmail());
        dto.setFirstname(user.getFirstname()); // 추가
        dto.setLastname(user.getLastname());   // 추가
        dto.setPhoneNumber(user.getPhoneNumber()); // 추가
        dto.setGender(user.getGender());
        dto.setDob(user.getDob());
        dto.setAge(user.getAge());
        dto.setTags(user.getTags());
        dto.setPreference(user.getPreference());
        dto.setTravelStyle(user.getTravelStyle());
        return dto;
    }
}
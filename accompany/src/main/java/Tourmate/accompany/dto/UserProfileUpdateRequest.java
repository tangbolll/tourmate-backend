package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserProfileUpdateRequest {
    private String nickname;
    private List<String> tags;
    private String profileImage;
}
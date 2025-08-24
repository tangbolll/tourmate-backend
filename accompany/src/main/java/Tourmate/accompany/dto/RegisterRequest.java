package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RegisterRequest {
    private String username;
    private String password;
    private String email;
    private String nickname;
    private String phoneNumber;
    private String firstname;
    private String lastname;
    private String gender;
    private Long age;
    private String profileImage;
    private List<String> tags;
    private List<String> preference;
}
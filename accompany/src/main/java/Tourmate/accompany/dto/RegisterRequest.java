package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate; // Added import
import java.util.List;
import jakarta.validation.constraints.NotBlank;

@Getter
@Setter
public class RegisterRequest {
    private String username;
    @NotBlank(message = "Password cannot be blank")
    private String password;
    private String email;
    private String nickname;
    private String phoneNumber;
    private String firstname;
    private String lastname;
    private String gender;
    private LocalDate dob; // Added dob field
    private Long age;
    private String profileImage;
    private List<String> tags;
    private List<String> preference;
    private boolean marketingConsent;
    private String travelStyle;
}
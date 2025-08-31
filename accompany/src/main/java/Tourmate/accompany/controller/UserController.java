package Tourmate.accompany.controller;

import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.UserDto;
import Tourmate.accompany.dto.UserProfileUpdateRequest; // Import UserProfileUpdateRequest
import Tourmate.accompany.dto.CompanionResponseDto;
import Tourmate.accompany.service.UserService;
import org.springframework.http.ResponseEntity; // Import ResponseEntity
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDto> getUserProfile(@PathVariable Long userId) {
        UserDto userDto = userService.getUserProfile(userId);
        return ResponseEntity.ok(userDto);
    }

    @GetMapping
    public List<UserDto> getAllUsers() { // UserDto를 반환하도록 변경
        return userService.getAllUserProfiles();
    }

    @PostMapping
    public User createUser(@RequestBody User user){
        return userService.saveUser(user);
    }

    @PutMapping("/{userId}") // Add PUT mapping
    public ResponseEntity<UserDto> updateUser(@PathVariable Long userId, @RequestBody UserProfileUpdateRequest request) {
        User updatedUser = userService.updateUserProfile(userId, request);
        return ResponseEntity.ok(UserDto.from(updatedUser));
    }

    @GetMapping("/check-nickname")
    public boolean checkNickname(@RequestParam String nickname) {
        return userService.isNicknameTaken(nickname);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CompanionResponseDto>> searchUsers(@RequestParam String nickname) {
        List<CompanionResponseDto> users = userService.searchUsersByNickname(nickname);
        return ResponseEntity.ok(users);
    }
    @PutMapping("/{userId}/profile-image")
    public ResponseEntity<String> uploadProfileImage(@PathVariable Long userId, @RequestParam("image") MultipartFile image) {
        try {
            String imageUrl = userService.saveProfileImage(userId, image);
            return ResponseEntity.ok(imageUrl);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to upload image: " + e.getMessage());
        }
    }

}

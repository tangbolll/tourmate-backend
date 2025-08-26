package Tourmate.accompany.controller;

import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.CompanionResponseDto;
import Tourmate.accompany.service.UserService;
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

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id){
        return userService.getUser(id);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PostMapping
    public User createUser(@RequestBody User user){
        return userService.saveUser(user);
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
}

package Tourmate.accompany.service;

import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.UserProfileUpdateRequest; // Import UserProfileUpdateRequest
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User getUser(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public User updateUserProfile(Long userId, UserProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (request.getNickname() != null && !request.getNickname().isEmpty()) {
            user.setNickname(request.getNickname());
        }
        if (request.getTags() != null) {
            user.setTags(request.getTags());
        }

        return userRepository.save(user);
    }

    // ✅ DTO를 반환하는 메서드 (Controller에서 사용)
    @Transactional(readOnly = true)
    public List<ChatRoomResponse> getChatRoomsForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        return user.getChatRooms().stream()
                .map(ChatRoomResponse::new)
                .collect(Collectors.toList());
    }

    // ✅ 도메인 객체를 반환하는 메서드 (내부 서비스에서 사용)
    @Transactional(readOnly = true)
    public List<ChatRoom> getChatRooms(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return Collections.emptyList();
        }
        return new ArrayList<>(user.getChatRooms()); // Set을 List로 변환
    }

    public boolean isNicknameTaken(String nickname) {
        return userRepository.findByNickname(nickname).isPresent();
    }
}

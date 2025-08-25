package Tourmate.accompany.service;

import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.domain.User;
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
// chat

//     @Transactional(readOnly = true)
//     public List<ChatRoomResponse> getChatRoomsForUser(Long userId) {
//         User user = userRepository.findById(userId)
//                 .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

//         // ✅ chatRooms를 사용하도록 변경
//         return user.getChatRooms().stream()
//                 .map(ChatRoomResponse::new)
//                 .collect(Collectors.toList());
  
    public List<ChatRoom> getChatRoomsForUser(Long userId) {
        return userRepository.findById(userId).orElse(null).getChatRoomList();

    }

    public boolean isNicknameTaken(String nickname) {
        return userRepository.findByNickname(nickname) != null;
    }
}

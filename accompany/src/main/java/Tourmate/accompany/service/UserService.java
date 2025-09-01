package Tourmate.accompany.service;

import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.UserDto;
import Tourmate.accompany.dto.UserProfileUpdateRequest; // Import UserProfileUpdateRequest
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.dto.CompanionResponseDto;
import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import java.util.UUID;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import io.awspring.cloud.s3.S3Template;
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
    private final S3Template s3Template;

    @Value("${spring.cloud.aws.s3.bucket}")
    private String bucketName;

    @Value("${spring.cloud.aws.s3.url}")
    private String s3Url;

    @Transactional(readOnly = true)
    public UserDto getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // Hibernate.initialize()를 사용하여 tags 컬렉션을 강제로 초기화
        // 이 코드가 있으면 JPA 세션이 닫히기 전에 데이터가 로딩됩니다.
        Hibernate.initialize(user.getTags());
        Hibernate.initialize(user.getPreference());


        // 이제 tags는 초기화되었으므로 DTO 변환이 안전하게 이루어집니다.
        return UserDto.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUserProfiles() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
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
        // Add this block to handle profileImage
        if (request.getProfileImage() != null) {
            user.setProfileImage(request.getProfileImage());
        } else {
            // Optionally, if profileImage is explicitly set to null/empty from frontend,
            // it means the user wants to remove their profile image.
            // You might want to set it to a default or null in the DB.
            // For now, if it's null, we won't update it, assuming frontend sends null if no change.
            // If frontend sends empty string for removal, handle it here.
            // user.setProfileImage(null); // Example for removal
        }

        Hibernate.initialize(user.getPreference()); // Add this line
        Hibernate.initialize(user.getFavoriteTourId()); // Add this line
        return userRepository.save(user);
    }

    // 유저 닉네임 검색
    public List<CompanionResponseDto> searchUsersByNickname(String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            return Collections.emptyList(); // 검색어가 없으면 빈 리스트 반환
        }

        return userRepository.findByNicknameContaining(nickname).stream()
                .map(CompanionResponseDto::new)
                .collect(Collectors.toList());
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

    public String saveProfileImage(Long userId, MultipartFile image) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        String originalFilename = image.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        String s3Key = "profile/" + uniqueFileName;

        s3Template.upload(bucketName, s3Key, image.getInputStream());

        String imageUrl = s3Url + s3Key;
        user.setProfileImage(imageUrl);
        userRepository.save(user);

        return imageUrl;
    }
}

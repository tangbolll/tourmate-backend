package Tourmate.accompany.service;

import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.LoginRequest;
import Tourmate.accompany.dto.RegisterRequest;
import Tourmate.accompany.dto.JwtResponse;
import Tourmate.accompany.jwt.JwtTokenProvider;
import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public User register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            System.out.println("오류: 이메일 '" + request.getEmail() + "'은(는) 이미 사용 중입니다.");
            throw new IllegalArgumentException("Email already in use.");
        }
        
        if (userRepository.findByNickname(request.getNickname()).isPresent()) {
            throw new IllegalArgumentException("Nickname already in use.");
        }

        User newUser = new User(
                
                passwordEncoder.encode(request.getPassword()),
                request.getEmail(),
                request.getNickname(),
                request.getPhoneNumber(),
                request.getFirstname(),
                request.getLastname(),
                request.getGender(),
                request.getDob(), // Added dob
                request.getAge(),
                request.getProfileImage(),
                request.getTags(),
                request.getPreference(),
                request.isMarketingConsent(),
                request.getTravelStyle()
        );
        newUser.setRegistrationDate(LocalDateTime.now()); // Set registration date

        return userRepository.save(newUser);
    }

    public boolean isEmailTaken(String email) {
        System.out.println("이메일 중복 확인 요청: " + email);
        try {
            boolean isTaken = userRepository.findByEmail(email).isPresent();
            System.out.println("이메일 '" + email + "' 중복 확인 결과: " + (isTaken ? "사용 중" : "사용 가능"));
            return isTaken;
        } catch (Exception e) {
            System.out.println("이메일 중복 확인 중 예상치 못한 오류 발생: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public JwtResponse login(LoginRequest request) {
        System.out.println("사용자 로그인 시도: " + request.getEmail());

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String token = jwtTokenProvider.createToken(authentication.getName());
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        System.out.println("오류: 인증 성공 후 사용자 저장소에서 이메일 " + request.getEmail() + "을(를) 찾을 수 없습니다.");
                        return new IllegalArgumentException("User not found after authentication.");
                    });

            System.out.println("사용자 " + request.getEmail() + " 로그인 성공.");
            return new JwtResponse(token, user.getUserId());
        } catch (org.springframework.security.core.AuthenticationException e) {
            System.out.println("사용자 " + request.getEmail() + " 인증 실패: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.out.println("사용자 " + request.getEmail() + " 로그인 중 예상치 못한 오류 발생: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public String resetPasswordNoEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User with email " + email + " not found."));

        // Generate a secure random password
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[12]; // 12 bytes for a reasonably strong password
        random.nextBytes(bytes);
        String newPassword = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        // Encode and update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user); // Save the updated user

        // Log for debugging (remove in production)
        System.out.println("비밀번호 재설정 (이메일 전송 없음) - 이메일: " + email + ", 새 비밀번호: " + newPassword);

        return newPassword; // Return the plain-text password
    }

    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " not found."));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password does not match.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        System.out.println("비밀번호 변경 성공 - 사용자 ID: " + userId);
    }
}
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
        return userRepository.findByEmail(email).isPresent();
    }

    public JwtResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtTokenProvider.createToken(authentication.getName());
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found after authentication."));

        return new JwtResponse(token, user.getUserId());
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

        return newPassword;
    }

    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " not found."));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password does not match.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
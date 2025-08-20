package Tourmate.accompany.service;

import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        long kakaoId = Long.parseLong(username);
        return userRepository.findByKakaoId(kakaoId)
                .map(user -> new org.springframework.security.core.userdetails.User(
                        user.getKakaoId().toString(),
                        "", // password is not used in social login
                        new ArrayList<>() // authorities
                ))
                .orElseThrow(() -> new UsernameNotFoundException("User not found with kakaoId: " + username));
    }
}

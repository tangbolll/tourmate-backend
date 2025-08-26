package Tourmate.accompany.repository;

import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByKakaoId(Long kakaoId);

    Optional<User> findByEmail(String email);
    Optional<User> findByUserId(Long userId);

    User findByNickname(String nickname);

    List<User> findByNicknameContaining(String nickname);
}
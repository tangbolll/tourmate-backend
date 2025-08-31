package Tourmate.accompany.repository;

import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String email);
    Optional<User> findByUserId(Long userId);

    Optional<User> findByNickname(String nickname);


    @Query("SELECT u FROM User u LEFT JOIN FETCH u.accompanyList WHERE u.userId = :userId")
    Optional<User> findByIdWithAccompanyList(@Param("userId") Long userId);
    List<User> findByNicknameContaining(String nickname);
}
package Tourmate.accompany.repository;

import Tourmate.accompany.domain.PostcardLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostcardLikeRepository extends JpaRepository<PostcardLike, Long> {
    Optional<PostcardLike> findByUser_UserIdAndPostcard_Id(Long userId, Long postcardId);
    List<PostcardLike> findByUser_UserId(Long userId);
}

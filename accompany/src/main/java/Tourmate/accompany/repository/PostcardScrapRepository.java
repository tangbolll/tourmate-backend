package Tourmate.accompany.repository;

import Tourmate.accompany.domain.PostcardScrap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PostcardScrapRepository extends JpaRepository<PostcardScrap, Long> {
    Optional<PostcardScrap> findByUser_UserIdAndPostcard_Id(Long userId, Long postcardId);
    List<PostcardScrap> findByUser_UserId(Long userId);
}

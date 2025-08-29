package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.AccompanyLike;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccompanyLikeRepository extends JpaRepository<AccompanyLike, Long> {
    Optional<AccompanyLike> findByUserAndAccompany(User user, Accompany accompany);
    long countByAccompany(Accompany accompany);
    boolean existsByUserAndAccompany(User user, Accompany accompany);
    List<AccompanyLike> findByUser(User user);
    List<AccompanyLike> findByUserAndAccompany_IdIn(User user, List<Long> accompanyIds);
}

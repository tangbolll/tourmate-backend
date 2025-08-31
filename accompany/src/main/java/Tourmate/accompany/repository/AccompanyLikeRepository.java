package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.AccompanyLike;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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
    
    // LazyInitializationException 해결을 위한 JOIN FETCH 메서드 추가
    @Query("SELECT DISTINCT al FROM AccompanyLike al " +
       "JOIN FETCH al.accompany a " +
       "LEFT JOIN FETCH a.ageGroup " +
       "LEFT JOIN FETCH a.category " +
       "LEFT JOIN FETCH a.tag " +
       "LEFT JOIN FETCH a.host " +
       "LEFT JOIN FETCH a.imageUrls " +    
       "WHERE al.user = :user")
    List<AccompanyLike> findByUserWithAccompanyDetails(@Param("user") User user);
}
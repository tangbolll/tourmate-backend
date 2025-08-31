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
    
    // 찜한 동행순 (ID 순 = 오래된 좋아요 순)
    @Query("SELECT DISTINCT al FROM AccompanyLike al " +
           "JOIN FETCH al.accompany a " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "WHERE al.user = :user " +
           "ORDER BY al.id ASC")
    List<AccompanyLike> findByUserOrderBySaved(@Param("user") User user);
    
    // 모집마감 임박순 (rec_end_date 오름차순, NULL 값은 마지막에)
    @Query("SELECT DISTINCT al FROM AccompanyLike al " +
           "JOIN FETCH al.accompany a " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "WHERE al.user = :user " +
           "ORDER BY a.recEndDate ASC NULLS LAST")
    List<AccompanyLike> findByUserOrderByRecEndDate(@Param("user") User user);
    
    // 여행일 빠른순 (trip_start_date 오름차순, NULL 값은 마지막에)
    @Query("SELECT DISTINCT al FROM AccompanyLike al " +
           "JOIN FETCH al.accompany a " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "WHERE al.user = :user " +
           "ORDER BY a.tripStartDate ASC NULLS LAST")
    List<AccompanyLike> findByUserOrderByTripStartDate(@Param("user") User user);
    
    // 기존 메서드는 유지 (호환성)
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
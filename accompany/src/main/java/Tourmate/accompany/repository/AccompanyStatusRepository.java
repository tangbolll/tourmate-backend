package Tourmate.accompany.repository;

import Tourmate.accompany.domain.AccompanyStatus;
import Tourmate.accompany.domain.AccompanyStatus.ApplicationStatus;
import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccompanyStatusRepository extends JpaRepository<AccompanyStatus, Long> {
    List<AccompanyStatus> findByUser_UserId(Long userId);
    @Query("SELECT as FROM AccompanyStatus as JOIN FETCH as.accompany JOIN FETCH as.user WHERE as.accompany = :accompany AND as.user = :user")
    Optional<AccompanyStatus> findByAccompanyAndUser(@Param("accompany") Accompany accompany, @Param("user") User user);
    List<AccompanyStatus> findByAccompanyId(Long accompanyId);
    Optional<AccompanyStatus> findByAccompanyIdAndUser_UserId(Long accompanyId, Long userId);

    // New methods for unread applications
    long countByAccompany_IdAndAccompany_Host_UserIdAndWatchedFalse(Long accompanyId, Long hostId);
    List<AccompanyStatus> findByAccompany_IdAndAccompany_Host_UserIdAndWatchedFalse(Long accompanyId, Long hostId);
    List<AccompanyStatus> findByAccompanyIdAndStatus(Long accompanyId, ApplicationStatus status);

    @Query("SELECT as FROM AccompanyStatus as JOIN FETCH as.user u LEFT JOIN FETCH u.tags WHERE as.accompany.id = :accompanyId AND as.status = :status")
    List<AccompanyStatus> findByAccompanyIdAndStatusWithUserAndTags(@Param("accompanyId") Long accompanyId, @Param("status") ApplicationStatus status);

    @Query("SELECT as FROM AccompanyStatus as JOIN FETCH as.accompany WHERE as.user.userId = :userId")
    List<AccompanyStatus> findByUser_UserIdWithAccompany(@Param("userId") Long userId);
}


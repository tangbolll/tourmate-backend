package Tourmate.accompany.repository;

import Tourmate.accompany.domain.AccompanyStatus;
import Tourmate.accompany.domain.AccompanyStatus.ApplicationStatus;
import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccompanyStatusRepository extends JpaRepository<AccompanyStatus, Long> {
    List<AccompanyStatus> findByUser_UserId(Long userId);
    Optional<AccompanyStatus> findByAccompanyAndUser(Accompany accompany, User user);
    List<AccompanyStatus> findByAccompanyId(Long accompanyId);
    Optional<AccompanyStatus> findByAccompanyIdAndUser_UserId(Long accompanyId, Long userId);
}
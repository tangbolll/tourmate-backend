package Tourmate.accompany.repository;

import Tourmate.accompany.domain.PostcardReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostcardReportRepository extends JpaRepository<PostcardReport, Long> {
    long countByPostcardId(Long postcardId);
    boolean existsByPostcard_IdAndReporter_UserId(Long postcardId, Long userId);

}

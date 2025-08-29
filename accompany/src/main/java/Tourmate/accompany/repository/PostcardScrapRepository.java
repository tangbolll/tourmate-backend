package Tourmate.accompany.repository;

import Tourmate.accompany.domain.PostcardScrap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PostcardScrapRepository extends JpaRepository<PostcardScrap, Long> {
    // 기존 메서드
    Optional<PostcardScrap> findByUser_UserIdAndPostcard_Id(Long userId, Long postcardId);
    List<PostcardScrap> findByUser_UserId(Long userId);
    
    // 스크랩한 날짜 순으로 정렬하는 새로운 메서드 추가
    List<PostcardScrap> findByUser_UserIdOrderByCreatedAtDesc(Long userId); // 최신순
    List<PostcardScrap> findByUser_UserIdOrderByCreatedAtAsc(Long userId);  // 오래된순

    // 여행시작일 기준 정렬 (가까운 순 - 오름차순)
    @Query("SELECT ps FROM PostcardScrap ps WHERE ps.user.userId = :userId ORDER BY ps.postcard.startDate ASC")
    List<PostcardScrap> findByUser_UserIdOrderByPostcardStartDateAsc(@Param("userId") Long userId);
}
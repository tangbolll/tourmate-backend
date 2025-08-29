package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.AccompanySummaryDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Collection; // Added
import Tourmate.accompany.domain.AccompanyStatus;

public interface AccompanyRepository extends JpaRepository<Accompany,Long> {
       
    Accompany findByTitle(String title);

    List<Accompany> findByTitleLike(String title);
    List<Accompany> findByHost(User host);           

    // 모든 세부사항과 함께 조회 (파라미터 제거)
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.participants " +
           "LEFT JOIN FETCH a.applicants " +
           "LEFT JOIN FETCH a.chatRoom")
    List<Accompany> findAllWithDetails();

    // imageUrls만 포함한 조회 메서드 추가
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.participants " +
           "LEFT JOIN FETCH a.applicants " +
           "LEFT JOIN FETCH a.chatRoom " +
           "WHERE a.id = :id")
    Optional<Accompany> findByIdWithImageUrls(@Param("id") Long id);
    
    // 기존 findByIdWithDetails는 그대로 유지
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.participants " +
           "LEFT JOIN FETCH a.applicants " +
           "WHERE a.id = :id")
    Optional<Accompany> findByIdWithDetails(@Param("id") Long id);
    

    // 특정 호스트가 만든 동행과 연관된 컬렉션들을 한 번에 페치 조인
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.participants " +
           "LEFT JOIN FETCH a.applicants " +
           "WHERE a.host = :host")
    List<Accompany> findByHostWithDetails(@Param("host") User host);

    @Query("SELECT DISTINCT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag")
    List<Accompany> findAllWithDetailsAndUserStatus(@Param("userId") Long userId);

       /**
        * 특정 날짜 범위 내에 있는 동행 목록 조회
        */
    // 가장 간단하고 안전한 방법
    @Query("SELECT DISTINCT a FROM Accompany a " +
           "LEFT JOIN AccompanyStatus acs ON a.id = acs.accompany.id " +
           "WHERE a.status = :status AND " +
           "(a.host.userId = :userId OR (acs.user.userId = :userId AND acs.status = :applicationStatus))")
    List<Accompany> findCompletedAccompaniesForUser(
    @Param("userId") Long userId,
    @Param("status") Accompany.AccompanyStatus status,  // 내부 enum 사용
    @Param("applicationStatus") AccompanyStatus.ApplicationStatus applicationStatus
);
    @Query("SELECT new Tourmate.accompany.dto.AccompanyMinimalDto(a.id, a.title, a.location, '') FROM Accompany a")
    List<Tourmate.accompany.dto.AccompanyMinimalDto> findAllMinimalSummaries();

    @Query("SELECT new Tourmate.accompany.dto.AccompanySummaryDto(" +
            "a.id, a.title, a.location, a.mainImageUrl, a.tripStartDate, a.tripEndDate, " +
            "CAST(SIZE(a.participants) AS long), a.maxRecruit) " +
            "FROM Accompany a")
    List<AccompanySummaryDto> findAllSummaryDetails();

    @Query("SELECT a.id, a.location, a.title, a.gender, a.maxRecruit, a.meetPlace, a.postDate, a.updateDate, a.views, a.recStartDate, a.recEndDate, a.tripStartDate, a.tripEndDate, a.intro, a.likeCount, a.status, a.ageGroup, a.imageUrls, a.category, a.tag, a.host, a.participants, a.applicants FROM Accompany a WHERE a.id IN :ids")
    List<Accompany> findAllByIdWithImageUrlsOnly(@Param("ids") Collection<Long> ids);

}


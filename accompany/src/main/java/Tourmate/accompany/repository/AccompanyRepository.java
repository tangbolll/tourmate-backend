package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
           "LEFT JOIN FETCH a.applicants")
    List<Accompany> findAllWithDetails();

    // imageUrls만 포함한 조회 메서드 추가
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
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
            "JOIN FETCH a.host h " + // 호스트는 항상 있어야 하므로 JOIN FETCH
            "LEFT JOIN FETCH a.imageUrls " +
            "LEFT JOIN FETCH a.ageGroup " +
            "LEFT JOIN FETCH a.category " +
            "LEFT JOIN FETCH a.tag " +
            "LEFT JOIN FETCH a.participants p " + // participants의 user_id도 필요한 경우
            "LEFT JOIN FETCH a.applicants ap " +  // applicants의 user_id도 필요한 경우
            "WHERE h = :host") // host 객체를 직접 파라미터로 받음
    List<Accompany> findByHostWithDetails(@Param("host") User host);
}

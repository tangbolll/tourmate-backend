package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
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

    // 모든 Accompany와 연관된 컬렉션들을 한 번에 페치 조인
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.comment " +
           "LEFT JOIN FETCH a.participants " +
           "LEFT JOIN FETCH a.applicants")
    List<Accompany> findAllWithDetails();

    // 특정 Accompany와 연관된 컬렉션들을 한 번에 페치 조인
    @Query("SELECT a FROM Accompany a " +
           "JOIN FETCH a.host " +
           "LEFT JOIN FETCH a.imageUrls " +
           "LEFT JOIN FETCH a.ageGroup " +
           "LEFT JOIN FETCH a.category " +
           "LEFT JOIN FETCH a.tag " +
           "LEFT JOIN FETCH a.comment " +
           "LEFT JOIN FETCH a.participants " +
           "LEFT JOIN FETCH a.applicants " +
           "WHERE a.id = :id")
    Optional<Accompany> findByIdWithDetails(@Param("id") Long id);
}

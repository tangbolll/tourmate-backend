package Tourmate.accompany.repository;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.MyTourFavorite;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MyTourFavoriteRepository extends JpaRepository<MyTourFavorite, Long> {

    // 특정 유저-여행 조합 즐겨찾기 조회
    @Query("SELECT f FROM MyTourFavorite f WHERE f.user.id = :userId AND f.tour.id = :tourId")
    Optional<MyTourFavorite> findByUserAndTourIds(@Param("userId") Long userId, @Param("tourId") Long tourId);

    // 유저가 즐겨찾기한 모든 여행 조회
    List<MyTourFavorite> findAllByUser(User user);
}

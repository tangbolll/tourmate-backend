package Tourmate.accompany.repository;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.MyTourFavorite;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MyTourFavoriteRepository extends JpaRepository<MyTourFavorite, Long> {

    // 특정 유저-여행 조합 즐겨찾기 조회
    @Query("SELECT f FROM MyTourFavorite f WHERE f.user.id = :userId AND f.tour.id = :tourId")
    Optional<MyTourFavorite> findByUserAndTourIds(@Param("userId") Long userId, @Param("tourId") Long tourId);

    List<MyTourFavorite> findByUser(User user);

    @Query("SELECT f.tour.id FROM MyTourFavorite f WHERE f.user.userId = :userId")
    Set<Long> findFavoriteTourIdsByUserId(@Param("userId") Long userId);

    // 유저가 즐겨찾기한 모든 여행 조회
    @Query("SELECT f FROM MyTourFavorite f WHERE f.user.userId = :userId")
    List<MyTourFavorite> findAllByUser(@Param("userId") Long userId);
}

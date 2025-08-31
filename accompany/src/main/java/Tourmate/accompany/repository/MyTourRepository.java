package Tourmate.accompany.repository;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MyTourRepository extends JpaRepository<MyTour,Long> {
    List<MyTour> findByOwnerUserId(Long ownerId);
    List<MyTour> findByOwner(User user);
    @Query("SELECT t FROM MyTour t " +
            "LEFT JOIN FETCH t.schedules " +
            "LEFT JOIN FETCH t.regions r " +
            "LEFT JOIN FETCH r.sigunguList " +
            "WHERE t.id = :id")
    Optional<MyTour> findByIdWithSchedules(@Param("id") Long id);

    @Query("SELECT t FROM MyTour t WHERE t.owner = :user OR :user MEMBER OF t.participants")
    List<MyTour> findToursByOwnerOrParticipant(@Param("user") User user);

}


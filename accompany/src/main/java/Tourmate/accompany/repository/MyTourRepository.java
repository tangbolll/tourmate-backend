package Tourmate.accompany.repository;

import Tourmate.accompany.domain.MyTour;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MyTourRepository extends JpaRepository<MyTour,Long> {
    List<MyTour> findByOwnerUserId(Long ownerId);

}

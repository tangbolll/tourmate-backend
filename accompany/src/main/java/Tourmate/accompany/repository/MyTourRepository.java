package Tourmate.accompany.repository;

import Tourmate.accompany.domain.MyTour;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MyTourRepository extends JpaRepository<MyTour,Long> {
}

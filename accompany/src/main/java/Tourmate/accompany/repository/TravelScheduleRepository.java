package Tourmate.accompany.repository;

import Tourmate.accompany.domain.TravelSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TravelScheduleRepository extends JpaRepository<TravelSchedule,Long> {
}

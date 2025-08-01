package Tourmate.accompany.repository;

import Tourmate.accompany.domain.TravelSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TravelScheduleRepository extends JpaRepository<TravelSchedule, Long> {
    List<TravelSchedule> findByTravelIdAndDate(Long travelId, LocalDate date);
    List<TravelSchedule> findByTravelId(Long travelId);
}

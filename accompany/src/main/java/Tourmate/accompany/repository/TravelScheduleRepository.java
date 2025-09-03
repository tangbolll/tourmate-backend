package Tourmate.accompany.repository;

import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.ExistingScheduleDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TravelScheduleRepository extends JpaRepository<TravelSchedule, Long> {
    List<TravelSchedule> findByTravelIdAndDate(Long travelId, LocalDate date);

    @Query("SELECT s FROM TravelSchedule s WHERE s.travel.id = :travelId")
    List<TravelSchedule> findByTravelId(@Param("travelId") Long travelId);

    List<ExistingScheduleDto> findAllByTravelId(Long travelId);
}

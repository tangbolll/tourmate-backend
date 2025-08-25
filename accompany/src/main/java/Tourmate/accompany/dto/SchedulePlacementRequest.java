package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class SchedulePlacementRequest {
    private List<AIGeneratedScheduleResponse> aiSchedules;
    private List<ExistingScheduleDto> existingSchedules;
    private List<LocalDate> dates;
    private TravelStyle travelStyle;
}

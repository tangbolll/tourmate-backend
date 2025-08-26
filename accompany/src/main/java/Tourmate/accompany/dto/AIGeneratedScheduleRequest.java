package Tourmate.accompany.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AIGeneratedScheduleRequest {
    private Long travelId;
    private List<LocalDate> dates;
    private TravelStyle style;
    private List<SelectedAttraction> attractionList;
}
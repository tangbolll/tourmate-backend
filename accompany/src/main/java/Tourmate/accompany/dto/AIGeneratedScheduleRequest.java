package Tourmate.accompany.dto;


import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AIGeneratedScheduleRequest {
    private List<SelectedAttraction> attractionList;
}

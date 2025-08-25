package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TimeSlot {
    private LocalDate date;
    private int hour; // 1~24
    private boolean occupied = false;
    private AIGeneratedScheduleResponse aiSchedule;
}
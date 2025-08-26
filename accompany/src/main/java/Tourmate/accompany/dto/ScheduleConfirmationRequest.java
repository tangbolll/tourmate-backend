package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ScheduleConfirmationRequest {
    private String scheduleTitle;
    private String location;
    private double latitude;
    private double longitude;
    private LocalDate date;
    private String timeSlot; // 예: "09-11" (9시 ~ 11시)
    private String tip;
}

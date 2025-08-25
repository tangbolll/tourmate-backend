package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ScheduleCreateRequest {
    private LocalDate date;

    private String timeSlot; //HH:mm ~ HH:mm

    private String title;
    private String tag;

    //관광지 정보 (API)
    private String attributeTitle;
    private String location;
    private double latitude;
    private double longitude;

    private String memo;
    private String tip;

    private Long travelId;
}

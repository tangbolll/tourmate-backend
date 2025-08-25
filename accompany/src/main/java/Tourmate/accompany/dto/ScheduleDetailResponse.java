package Tourmate.accompany.dto;

import Tourmate.accompany.domain.TravelSchedule;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ScheduleDetailResponse {
    private Long id;
    private LocalDate date;
    private String timeSlot;
    private String title;
    private String tag;
    private String attributeTitle;
    private String location;
    private double latitude;
    private double longitude;
    private String memo;
    private String tip;

    public ScheduleDetailResponse(TravelSchedule schedule) {
        this.id = schedule.getId();
        this.date = schedule.getDate();
        this.timeSlot = schedule.getTimeSlot();
        this.title = schedule.getTitle();
        this.tag = schedule.getTag();
        this.attributeTitle = schedule.getAttributeTitle();
        this.location = schedule.getLocation();
        this.latitude = schedule.getLatitude();
        this.longitude = schedule.getLongitude();
        this.memo = schedule.getMemo();
        this.tip = schedule.getTip();
    }
}
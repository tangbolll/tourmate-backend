package Tourmate.accompany.dto;

import Tourmate.accompany.domain.TravelSchedule;

import java.time.LocalDate;

public class ScheduleDetailResponse {
    private Long id;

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

    private Long travelId;

    public ScheduleDetailResponse(TravelSchedule travelSchedule) {
        this.id = travelSchedule.getId();
        this.date = travelSchedule.getDate();
        this.timeSlot = travelSchedule.getTimeSlot();
        this.title = travelSchedule.getTitle();
        this.tag = travelSchedule.getTag();
        this.attributeTitle = travelSchedule.getAttributeTitle();
        this.location = travelSchedule.getLocation();
        this.latitude = travelSchedule.getLatitude();
        this.longitude = travelSchedule.getLongitude();
        this.memo = travelSchedule.getMemo();
        this.travelId = travelSchedule.getTravel().getId();
    }
}

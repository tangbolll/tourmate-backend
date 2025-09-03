package Tourmate.accompany.dto;

import Tourmate.accompany.domain.TravelSchedule;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Getter
@NoArgsConstructor
public class TravelScheduleResponse {

    private Long id;
    private String date;
    private String dayDescription;
    private String startTime;
    private String endTime;
    private String title;
    private String tag;
    private String attributeTitle;
    private String location;
    private double latitude;
    private double longitude;
    private String memo;
    private String tip;

    public TravelScheduleResponse(TravelSchedule schedule) {
        this.id = schedule.getId();
        this.date = (schedule.getDate() != null) ? schedule.getDate().toString() : null;
        this.dayDescription = schedule.getDayDescription();
        this.title = schedule.getTitle();
        this.tag = schedule.getTag();
        this.attributeTitle = schedule.getAttributeTitle();
        this.location = schedule.getLocation();
        this.latitude = schedule.getLatitude();
        this.longitude = schedule.getLongitude();
        this.memo = schedule.getMemo();
        this.tip = schedule.getTip();

        // timeSlot을 startTime과 endTime으로 분리
        if (schedule.getTimeSlot() != null && schedule.getTimeSlot().contains(" ~ ")) {
            String[] timeParts = schedule.getTimeSlot().split(" ~ ");
            this.startTime = timeParts[0];
            this.endTime = timeParts[1];
        } else {
            // timeSlot이 null이거나 형식이 잘못된 경우 기본값 설정
            this.startTime = "00:00";
            this.endTime = "00:00";
        }
    }
}
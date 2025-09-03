package Tourmate.accompany.dto;

import Tourmate.accompany.domain.TravelSchedule;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TravelScheduleDTO {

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

    // TravelSchedule 엔티티를 인자로 받아 DTO 객체를 생성하는 생성자
    public TravelScheduleDTO(TravelSchedule schedule) {
        this.id = schedule.getId();
        this.title = schedule.getTitle();
        this.date = (schedule.getDate() != null) ? schedule.getDate().toString() : null;
        this.dayDescription = schedule.getDayDescription();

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

        this.location = schedule.getLocation();
        this.memo = schedule.getMemo();
        this.tag = schedule.getTag();
        this.latitude = schedule.getLatitude();
        this.longitude = schedule.getLongitude();
        this.attributeTitle = schedule.getAttributeTitle();
        this.tip = schedule.getTip();
    }


}
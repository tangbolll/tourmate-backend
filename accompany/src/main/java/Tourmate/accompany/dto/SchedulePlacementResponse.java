package Tourmate.accompany.dto;

import Tourmate.accompany.domain.TravelSchedule;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SchedulePlacementResponse {

    private LocalDate date;
    private String timeSlot;
    private String title;
    private String tag;
    private String attributeTitle;  // 일정 이름
    private String location;       // 장소 주소

    @Setter(AccessLevel.NONE) // tip은 setter 없음
    private String tip;

    public SchedulePlacementResponse(TravelSchedule schedule) {
        this.date = schedule.getDate();
        this.timeSlot = schedule.getTimeSlot();
        this.title = schedule.getTitle();
        this.tag = schedule.getTag();
        this.attributeTitle = schedule.getAttributeTitle();
        this.location = schedule.getLocation();
        // tip은 AI 생성 시 따로 set
    }

    public void setTip(String tip) {
        this.tip = tip;
    }
}

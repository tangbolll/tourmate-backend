package Tourmate.accompany.dto;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AIGeneratedScheduleResponse {
    private String attractionName;
    private String scheduleTitle;
    private String tip;
    private int stayDuration;
    private double latitude;
    private double longitude;
    private String location; //관광지 주소

    // Jackson 역직렬화를 위해 기본 생성자
    public AIGeneratedScheduleResponse() {}

    // 선택된 관광지 엔티티/VO로부터 만드는 팩토리
    public static AIGeneratedScheduleResponse fromAttraction(SelectedAttraction a) {
        AIGeneratedScheduleResponse dto = new AIGeneratedScheduleResponse();
        dto.setAttractionName(a.getAttractionName());
        dto.setLatitude(a.getLatitude());
        dto.setLongitude(a.getLongitude());
        dto.setLocation(a.getLocation());
        return dto;
    }

    public TravelSchedule toEntity(MyTour tour) {
        TravelSchedule entity = new TravelSchedule();
        entity.setTravel(tour);
        entity.setTitle(this.scheduleTitle);     // 일정명
        entity.setAttributeTitle(this.attractionName); // 관광지명
        entity.setTip(this.tip);
        entity.setStayDuration(this.stayDuration); // 엔티티에 int stayDuration 필드 추가 필요 (아니면 삭제)
        entity.setLatitude(this.latitude);
        entity.setLongitude(this.longitude);
        entity.setLocation(this.location);
        // 필요에 따라 date, timeSlot 등 추가 세팅(적절한 값이 있는 경우)
        return entity;
    }
}

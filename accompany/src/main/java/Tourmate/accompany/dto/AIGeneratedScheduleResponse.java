package Tourmate.accompany.dto;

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
}

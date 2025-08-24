package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ExistingScheduleDto {
    private LocalDate date;
    private String timeSlot;
    private String title;
    private String attributeTitle; //관광지 이름
    private String location; //관광지 주소
    private double latitude;
    private double longitude;
}

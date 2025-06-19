package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MyTourCreatedRequest {
    private String title;
    private String locationName; //API에서 가져옴
    private String periodType;

    private LocalDate startDate;
    private LocalDate endDate;
    private Integer nightCount;
    private Integer dayCount;

    private Long ownerId; // 로그인 유저에서 가져오는 걸로 변경
    
}

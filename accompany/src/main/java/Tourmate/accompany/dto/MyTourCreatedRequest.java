package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MyTourCreatedRequest {
    private String title;

    private List<Long> areaCode; //시도 코드
    private List<Long> sigunguCode; //시군구 코드
    private List<String> areaName; //시도 코드
    private List<String> sigunguName; //시군구 코드


    private Long periodType; // 1= 날짜로, 2= 기간으로

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private Integer nightCount;
    private Integer dayCount;

    private Long ownerId; // 로그인 유저에서 가져오는 걸로 변경
    
}

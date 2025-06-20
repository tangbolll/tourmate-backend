package Tourmate.accompany.dto;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class MyTourDetailResponse {
    private Long id;

    private String title;

    private List<Long> areaCode; //시도 코드
    private List<Long> sigunguCode; //시군구 코드

    private Long periodType;

    //periodType = 날짜별
    private LocalDate startDate;
    private LocalDate endDate;

    //periodType = 일정별
    private Integer nightCount;  //n박
    private Integer dayCount;  //n일

    private boolean isFavorite;

    private List<Long> scheduleId;

    private Long ownerId;

    public MyTourDetailResponse(MyTour myTour){
        this.id = myTour.getId();
        this.title = myTour.getTitle();
        this.areaCode = myTour.getAreaCode();
        this.sigunguCode = myTour.getSigunguCode();
        this.periodType = myTour.getPeriodType();
        this.startDate = myTour.getStartDate();
        this.endDate = myTour.getEndDate();
        this.nightCount = myTour.getNightCount();
        this.dayCount = myTour.getDayCount();
        this.isFavorite = myTour.isFavorite();

        //느릴거 같기도 하고
        this.scheduleId = myTour.getSchedules().stream()
                .map(TravelSchedule::getId)
                .collect(Collectors.toList());

        this.ownerId = myTour.getOwner().getUserId();

    }

}

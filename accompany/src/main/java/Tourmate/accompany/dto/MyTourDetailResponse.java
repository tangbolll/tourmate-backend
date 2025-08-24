package Tourmate.accompany.dto;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Region;
import Tourmate.accompany.domain.Sigungu;
import Tourmate.accompany.domain.TravelSchedule;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
public class MyTourDetailResponse {

    private Long id;
    private String title;
    private Long periodType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer nightCount;
    private Integer dayCount;
    private Long ownerId;
    private Boolean isFavorite = false;

    private List<Long> scheduleId;
    private List<RegionDTO> regions = new ArrayList<>(); // 계층 구조

    public MyTourDetailResponse(MyTour myTour) {
        this.id = myTour.getId();
        this.title = myTour.getTitle();
        this.periodType = myTour.getPeriodType();
        this.startDate = myTour.getStartDate();
        this.endDate = myTour.getEndDate();
        this.nightCount = myTour.getNightCount();
        this.dayCount = myTour.getDayCount();
        this.ownerId = myTour.getOwner().getUserId();
        this.isFavorite = myTour.getIsFavorite();

        // TravelSchedule ID 리스트
        this.scheduleId = myTour.getSchedules().stream()
                .map(TravelSchedule::getId)
                .collect(Collectors.toList());

        // Region → Sigungu 변환
        if (myTour.getRegions() != null) {
            for (Region r : myTour.getRegions()) {
                RegionDTO regionDTO = new RegionDTO();
                regionDTO.setAreaCode(r.getAreaCode());
                regionDTO.setAreaName(r.getAreaName());

                List<RegionDTO.SigunguDTO> sggList = new ArrayList<>();
                if (r.getSigunguList() != null) {
                    for (Sigungu s : r.getSigunguList()) {
                        RegionDTO.SigunguDTO sggDTO = new RegionDTO.SigunguDTO();
                        sggDTO.setKey(s.getCode());
                        sggDTO.setName(s.getName());
                        sggList.add(sggDTO);
                    }
                }
                regionDTO.setSigungu(sggList);
                this.regions.add(regionDTO);
            }
        }
    }

    // ✅ Region DTO
    @Getter
    @Setter
    public static class RegionDTO {
        private Long areaCode;
        private String areaName;
        private List<SigunguDTO> sigungu = new ArrayList<>();

        // ✅ Sigungu DTO
        @Getter
        @Setter
        public static class SigunguDTO {
            private Long key;
            private String name;
        }
    }
}

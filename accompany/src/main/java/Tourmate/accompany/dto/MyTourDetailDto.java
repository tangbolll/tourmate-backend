package Tourmate.accompany.dto;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Region;
import Tourmate.accompany.domain.Sigungu;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.domain.User;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
public class MyTourDetailDto {

    private Long id;
    private String title;
    private Long periodType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer nightCount;
    private Integer dayCount;
    private Long ownerId;
    private boolean isFavorite; // 즐겨찾기 여부

    private List<ScheduleDto> schedules = new ArrayList<>();
    private List<RegionDto> regions = new ArrayList<>();
    private List<ParticipantDto> participants = new ArrayList<>();

    // 생성자
    public MyTourDetailDto(MyTour myTour, boolean isFavorite) {
        this.id = myTour.getId();
        this.title = myTour.getTitle();
        this.periodType = myTour.getPeriodType();
        this.startDate = myTour.getStartDate();
        this.endDate = myTour.getEndDate();
        this.nightCount = myTour.getNightCount();
        this.dayCount = myTour.getDayCount();
        this.ownerId = myTour.getOwner().getUserId();
        this.isFavorite = isFavorite;

        System.out.println("DTO 생성 - 투어 " + myTour.getId() + ", 즐겨찾기: " + isFavorite);


        // 스케줄 변환
        if (myTour.getSchedules() != null) {
            this.schedules = myTour.getSchedules().stream()
                    .map(ScheduleDto::new)
                    .collect(Collectors.toList());
        }

        // 지역 변환
        if (myTour.getRegions() != null) {
            for (Region region : myTour.getRegions()) {
                RegionDto regionDto = new RegionDto();
                regionDto.setAreaCode(region.getAreaCode());
                regionDto.setAreaName(region.getAreaName());

                List<RegionDto.SigunguDto> sggList = new ArrayList<>();
                if (region.getSigunguList() != null) {
                    for (Sigungu s : region.getSigunguList()) {
                        RegionDto.SigunguDto sggDto = new RegionDto.SigunguDto();
                        sggDto.setKey(s.getCode());
                        sggDto.setName(s.getName());
                        sggList.add(sggDto);
                    }
                }
                regionDto.setSigungu(sggList);
                this.regions.add(regionDto);
            }
        }

        // 동반자 변환
        if (myTour.getParticipants() != null) {
            Long ownerId = myTour.getOwner().getUserId();
            this.participants = myTour.getParticipants().stream()
                    .map(user -> new ParticipantDto(user, ownerId))
                    .collect(Collectors.toList());
        }
    }

    @Getter
    @Setter
    public static class ScheduleDto {
        private Long id;
        private String title;
        private String date;
        private String startTime;
        private String endTime;
        private String tag;
        private String location;
        private double latitude;
        private double longitude;
        private String attributeTitle;
        private String memo;
        private String tip;

        public ScheduleDto(TravelSchedule schedule) {
            this.id = schedule.getId();
            this.title = schedule.getTitle();
            this.date = schedule.getDate() != null ? schedule.getDate().toString() : null;
            if (schedule.getTimeSlot() != null && schedule.getTimeSlot().contains(" ~ ")) {
                String[] parts = schedule.getTimeSlot().split(" ~ ");
                this.startTime = parts[0];
                this.endTime = parts[1];
            } else {
                this.startTime = "00:00";
                this.endTime = "00:00";
            }
            this.tag = schedule.getTag();
            this.location = schedule.getLocation();
            this.latitude = schedule.getLatitude();
            this.longitude = schedule.getLongitude();
            this.attributeTitle = schedule.getAttributeTitle();
            this.memo = schedule.getMemo();
            this.tip = schedule.getTip();
        }
    }

    @Getter
    @Setter
    public static class RegionDto {
        private Long areaCode;
        private String areaName;
        private List<SigunguDto> sigungu = new ArrayList<>();

        @Getter
        @Setter
        public static class SigunguDto {
            private Long key;
            private String name;
        }
    }

    @Getter
    @Setter
    public static class ParticipantDto {
        private Long userId;
        private String nickname;
        private String profileImageUrl;
        private boolean isOwner;

        public ParticipantDto(User user, Long ownerId) {
            this.userId = user.getUserId();
            this.nickname = user.getNickname();
            this.profileImageUrl = user.getProfileImage();
            this.isOwner = user.getUserId().equals(ownerId);
        }
    }
}

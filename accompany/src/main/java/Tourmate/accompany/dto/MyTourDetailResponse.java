package Tourmate.accompany.dto;

import Tourmate.accompany.domain.*;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    private List<ScheduleDTO> schedules = new ArrayList<>();
    private List<RegionDTO> regions = new ArrayList<>(); // 계층 구조
    private List<CompanionResponseDto> participants = new ArrayList<>();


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
        // TravelSchedule 객체를 ScheduleDTO 객체로 변환하여 리스트에 추가합니다.
        if (myTour.getSchedules() != null) {
            this.schedules = myTour.getSchedules().stream()
                    .map(ScheduleDTO::new) // TravelSchedule을 ScheduleDTO로 변환
                    .collect(Collectors.toList());
        }

        // Region -> Sigungu 변환 (기존 로직 유지)
        if (myTour.getRegions() != null) {
            // ... (기존 Region 변환 로직은 그대로 둡니다)
        }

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

        if (myTour.getParticipants() != null) {
            // 'myTour' 객체에서 owner의 ID를 가져옵니다.
            Long ownerId = myTour.getOwner().getUserId();

            this.participants = myTour.getParticipants().stream()
                    // ParticipantDTO(또는 CompanionResponseDto) 생성자에 User 객체와 owner의 ID를 넘겨줍니다.
                    .map(user -> new CompanionResponseDto(user, ownerId)) // 👈 빠져있던 ownerId를 채워줍니다.
                    .collect(Collectors.toList());
        }
    }
    // ✅ ScheduleDTO
    @Getter
    @Setter
    public static class ScheduleDTO {
        private Long id;
        private String date;
        private String startTime;
        private String endTime;
        private String title;
        private String tag;

        //관광지 정보 (API)
        private String attributeTitle; //일정 이름
        private String location;
        private double latitude;
        private double longitude;

        @Column(length = 1000)
        private String memo;

        private String tip;
        // 필요한 다른 필드들을 여기에 추가하세요 (예: latitude, longitude 등)

        public ScheduleDTO(TravelSchedule schedule) {
            this.id = schedule.getId();
            this.title = schedule.getTitle();
            this.date = schedule.getDate() != null ? schedule.getDate().toString() : null;

            // --- FIX: timeSlot을 분리하여 startTime, endTime에 할당 ---
            if (schedule.getTimeSlot() != null && schedule.getTimeSlot().contains(" ~ ")) {
                String[] timeParts = schedule.getTimeSlot().split(" ~ ");
                this.startTime = timeParts[0];
                this.endTime = timeParts[1];
            } else {
                // 기본값 또는 예외 처리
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

    @Getter
    @Setter
    public static class ParticipantDTO {
        private Long userId;
        private String nickname;
        private String profileImageUrl;
        private boolean isOwner; // 방장 여부를 알려주는 필드

        public ParticipantDTO(User user, Long ownerId) {
            this.userId = user.getUserId();
            this.nickname = user.getNickname();
            this.profileImageUrl = user.getProfileImage();
            // 이 사용자의 ID와 여행의 owner ID가 같으면 true
            this.isOwner = user.getUserId().equals(ownerId);
        }
    }
}

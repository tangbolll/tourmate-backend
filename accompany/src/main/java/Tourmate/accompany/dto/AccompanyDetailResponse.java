package Tourmate.accompany.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AccompanyDetailResponse {
    private Long id;
    private Long userId;
    private String title;
    private String location;
    private String meetingPoint; // 변수명 통일

    private LocalDate travelStartDate;
    private LocalDate travelEndDate;

    private LocalDate recruitmentStartDate;
    private LocalDate recruitmentEndDate;

    private String description;
    private List<String> images;
    private String gender;
    private List<String> ageRange;

    private List<String> category;
    private List<String> tags;
    private List<Long> member;
    private List<Long> applyMember;

    private LocalDateTime createdAt; // 자동 설정
    private String createdBy;
    private Long views = 0L;

}


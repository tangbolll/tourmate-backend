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
    private long currentParticipants;
    private long maxParticipants;
    private boolean liked;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long views = 0L;
    private Long comment;

    public AccompanyDetailResponse(
            Long id,
            Long userId,
            String title,
            String location,
            String meetingPoint,
            LocalDate travelStartDate,
            LocalDate travelEndDate,
            LocalDate recruitmentStartDate,
            LocalDate recruitmentEndDate,
            String description,
            List<String> images,
            String gender,
            List<String> ageRange,
            List<String> category,
            List<String> tags,
            List<Long> member,
            List<Long> applyMember,
            long currentParticipants,
            long maxParticipants,
            boolean liked,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Long views,
            Long comment

    ) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.location = location;
        this.meetingPoint = meetingPoint;
        this.travelStartDate = travelStartDate;
        this.travelEndDate = travelEndDate;
        this.recruitmentStartDate = recruitmentStartDate;
        this.recruitmentEndDate = recruitmentEndDate;
        this.description = description;
        this.images = images;
        this.gender = gender;
        this.ageRange = ageRange;
        this.category = category;
        this.tags = tags;
        this.member = member;
        this.applyMember = applyMember;
        this.currentParticipants = currentParticipants;
        this.maxParticipants = maxParticipants;
        this.liked = liked;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.views = views;
        this.comment = comment;

    }

}


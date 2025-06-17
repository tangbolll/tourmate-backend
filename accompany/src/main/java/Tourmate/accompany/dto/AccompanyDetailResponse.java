package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AccompanyDetailResponse {
    private Long id;
    private Long userId;
    private String title;
    private String location;
    private String meetPlace; // 변수명 통일

    private LocalDate tripStartDate;
    private LocalDate tripEndDate;

    private LocalDate recStartDate;
    private LocalDate recEndDate;

    private String intro;
    private List<String> imageUrl;
    private String gender;
    private List<String> ageGroup;

    private List<String> category;
    private List<String> tag;
    private List<User> member;
    private List<User> applyMember;
    private long currentParticipants;
    private long maxRecruit;
    private boolean liked;

    private LocalDateTime postDate;
    private LocalDateTime updateDate;
    private Long views = 0L;
    private List<String> comment;

    public AccompanyDetailResponse(Accompany accompany) {
        this.id = accompany.getId();
        this.userId = accompany.getHost().getUserId(); // 예시, 실제 구조에 맞게 수정
        this.title = accompany.getTitle();
        this.location = accompany.getLocation();
        this.meetPlace = accompany.getMeetPlace();
        this.tripStartDate = accompany.getTripStartDate();
        this.tripEndDate = accompany.getTripEndDate();
        this.recStartDate = accompany.getRecStartDate();
        this.recEndDate = accompany.getRecEndDate();
        this.intro = accompany.getIntro();
        this.imageUrl = accompany.getImageUrl();
        this.gender = accompany.getGender();
        this.ageGroup = accompany.getAgeGroup();
        this.category = accompany.getCategory();
        this.tag = accompany.getTag();
        this.member = accompany.getParticipants(); // 예시, 실제 구조에 맞게
        this.applyMember = accompany.getApplicants(); // 예시, 실제 구조에 맞게
        this.maxRecruit = accompany.getMaxRecruit();
        this.liked = accompany.isLiked();
        this.postDate = accompany.getPostDate();
        this.updateDate = accompany.getUpdateDate();
        this.views = accompany.getViews();
        this.comment = accompany.getComment();

    }

}


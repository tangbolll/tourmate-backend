package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class AccompanyDetailResponse {
    private Long id;
    private Long userId;
    private String nickname;
    private String title;
    private String location;
    private String meetPlace;

    private LocalDate tripStartDate;
    private LocalDate tripEndDate;
    private LocalDate recStartDate;
    private LocalDate recEndDate;

    private String intro;
    private List<String> images; 
    private String gender;
    private Set<String> ageGroup;

    private Set<String> category;
    private Set<String> tag;
    private Set<User> member;
    private Set<User> applyMember;
    private long currentParticipants;
    private long maxRecruit;
    private int likeCount;

    private LocalDateTime postDate;
    private LocalDateTime updateDate;
    private Long views = 0L;
    private String userApplicationStatus;
    private String accompanyStatus;
    
    // 🔥 기존 생성자 (userId 없이) - 기존 코드 호환성 유지
    public AccompanyDetailResponse(Accompany accompany) {
        this(accompany, null); // userId를 null로 전달
    }

    // 🔥 새로운 생성자 (userId 포함)
    public AccompanyDetailResponse(Accompany accompany, Long requestingUserId) {
        try {
            this.id = accompany.getId();
            
            if (accompany.getHost() != null) {
                this.userId = accompany.getHost().getUserId();
                this.nickname = accompany.getHost().getNickname();
            } else {
                this.userId = null;
                System.out.println("⚠️ Host가 null인 동행: ID=" + accompany.getId());
            }
            
            this.title = accompany.getTitle();
            this.location = accompany.getLocation();
            this.meetPlace = accompany.getMeetPlace();
            this.tripStartDate = accompany.getTripStartDate();
            this.tripEndDate = accompany.getTripEndDate();
            this.recStartDate = accompany.getRecStartDate();
            this.recEndDate = accompany.getRecEndDate();
            this.intro = accompany.getIntro();
            
            this.images = accompany.getImageUrls() != null
                ? new ArrayList<>(accompany.getImageUrls())
                : new ArrayList<>();
                
            this.gender = accompany.getGender();
            this.ageGroup = accompany.getAgeGroup() != null ? accompany.getAgeGroup() : new HashSet<>();
            this.category = accompany.getCategory() != null ? accompany.getCategory() : new HashSet<>();
            this.tag = accompany.getTag() != null ? accompany.getTag() : new HashSet<>();
            this.member = accompany.getParticipants() != null ? accompany.getParticipants() : new HashSet<>();
            this.applyMember = accompany.getApplicants() != null ? accompany.getApplicants() : new HashSet<>();
            this.maxRecruit = accompany.getMaxRecruit();
            this.likeCount = accompany.getLikeCount();
            this.postDate = accompany.getPostDate();
            this.updateDate = accompany.getUpdateDate();
            this.views = accompany.getViews();

            this.accompanyStatus = accompany.getStatus() != null 
                ? accompany.getStatus().name() 
                : "RECRUITING";
            
            // 🔥 사용자 신청 상태 계산
            this.userApplicationStatus = null;
            
        } catch (Exception e) {
            System.err.println("❌ AccompanyDetailResponse 생성 중 오류: " + e.getMessage());
            throw e;
        }
    }

    // setter 메서드 (기존 호환성 유지)
    public void setUserApplicationStatus(String userApplicationStatus) {
        this.userApplicationStatus = userApplicationStatus;
    }
}
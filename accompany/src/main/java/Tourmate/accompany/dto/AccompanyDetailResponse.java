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
import lombok.Setter; // Setter import 추가

@Getter 
@Setter // Setter 어노테이션 추가
public class AccompanyDetailResponse {
    private Long id;          // 동행 ID
    private Long userId;      // 호스트(사용자) ID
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
    private int likeCount; // liked 대신 likeCount 추가

    private LocalDateTime postDate;
    private LocalDateTime updateDate;
    private Long views = 0L;
    private String userApplicationStatus; // 사용자의 신청 상태 필드
    private String accompanyStatus; // 동행 자체의 상태 필드
    

    public AccompanyDetailResponse(Accompany accompany) {
        try {
            // 동행 ID 설정
            this.id = accompany.getId();
            
            // 호스트(사용자) ID 설정 - NULL 체크 중요!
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
            String serverBaseUrl = "http://172.30.1.85:8080"; // 본인 IP로 변경 필요
            this.images = accompany.getImageUrls() != null
                ? accompany.getImageUrls().stream()
                    .map(url -> url.startsWith("http") ? url : serverBaseUrl + url)
                    .collect(Collectors.toList())
                : new ArrayList<>();
            this.gender = accompany.getGender();
            this.ageGroup = accompany.getAgeGroup() != null ? accompany.getAgeGroup() : new HashSet<>();
            this.category = accompany.getCategory() != null ? accompany.getCategory() : new HashSet<>();
            this.tag = accompany.getTag() != null ? accompany.getTag() : new HashSet<>();
            this.member = accompany.getParticipants() != null ? accompany.getParticipants() : new HashSet<>();
            this.applyMember = accompany.getApplicants() != null ? accompany.getApplicants() : new HashSet<>();
            this.maxRecruit = accompany.getMaxRecruit();
            this.likeCount = accompany.getLikeCount(); // likeCount 초기화
            this.postDate = accompany.getPostDate();
            this.updateDate = accompany.getUpdateDate();
            this.views = accompany.getViews();
            // this.accompanyStatus = accompany.getStatus().name(); // 동행 자체의 상태 매핑

            // 동행 상태가 null인 경우 기본값 설정
            this.accompanyStatus = accompany.getStatus() != null 
            ? accompany.getStatus().name() 
            : "RECRUITING"; 
            
        } catch (Exception e) {
            System.err.println("❌ AccompanyDetailResponse 생성 중 오류: " + e.getMessage());
            System.err.println("❌ 동행 ID: " + accompany.getId());
            System.err.println("❌ Host 정보: " + accompany.getHost());
            throw e;
        }
    }

    // 사용자의 신청 상태를 설정하는 setter (AccompanyService에서 사용)
    public void setUserApplicationStatus(String userApplicationStatus) {
        this.userApplicationStatus = userApplicationStatus;
    }
}
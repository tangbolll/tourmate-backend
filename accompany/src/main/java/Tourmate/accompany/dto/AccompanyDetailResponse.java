
package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;
import lombok.Getter;

@Getter 
public class AccompanyDetailResponse {
    private Long id;          // 동행 ID
    private Long userId;      // 호스트(사용자) ID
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
        try {
            // 동행 ID 설정
            this.id = accompany.getId();
            
            // 호스트(사용자) ID 설정 - NULL 체크 중요!
            if (accompany.getHost() != null) {
                this.userId = accompany.getHost().getUserId();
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
            String serverBaseUrl = "http://192.168.35.218:8080"; // 또는 설정파일에서 주입
            this.images = accompany.getImageUrls() != null
                ? accompany.getImageUrls().stream()
                    .map(url -> url.startsWith("http") ? url : serverBaseUrl + url)
                    .collect(Collectors.toList())
                : new ArrayList<>();
            this.gender = accompany.getGender();
            this.ageGroup = accompany.getAgeGroup() != null ? accompany.getAgeGroup() : new ArrayList<>();
            this.category = accompany.getCategory() != null ? accompany.getCategory() : new ArrayList<>();
            this.tag = accompany.getTag() != null ? accompany.getTag() : new ArrayList<>();
            this.member = accompany.getParticipants() != null ? accompany.getParticipants() : new ArrayList<>();
            this.applyMember = accompany.getApplicants() != null ? accompany.getApplicants() : new ArrayList<>();
            this.maxRecruit = accompany.getMaxRecruit();
            this.postDate = accompany.getPostDate();
            this.updateDate = accompany.getUpdateDate();
            this.views = accompany.getViews();
            this.comment = accompany.getComment() != null ? accompany.getComment() : new ArrayList<>();
            
        } catch (Exception e) {
            System.err.println("❌ AccompanyDetailResponse 생성 중 오류: " + e.getMessage());
            System.err.println("❌ 동행 ID: " + accompany.getId());
            System.err.println("❌ Host 정보: " + accompany.getHost());
            throw e;
        }
    }
}
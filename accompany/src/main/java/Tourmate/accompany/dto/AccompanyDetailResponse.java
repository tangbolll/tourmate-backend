package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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
    private String mainImageUrl; // 🔥 추가된 필드
    private String gender;
    private Set<String> ageGroup;

    private Set<String> category;
    private List<String> tag;
    
    private Set<UserSimpleDTO> member;
    private Set<UserSimpleDTO> applyMember;
    
    private long currentParticipants;
    private long maxRecruit;
    private int likeCount;

    private LocalDateTime postDate;
    private LocalDateTime updateDate;
    private Long views = 0L;
    private String userApplicationStatus;
    private String accompanyStatus;

    // 기존 생성자 (userId 없이) - 기존 코드 호환성 유지
    public AccompanyDetailResponse(Accompany accompany) {
        this(accompany, null);
    }

    // 새로운 생성자 (userId 포함)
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

            // 🔥 mainImageUrl 설정 로직 추가
            this.mainImageUrl = accompany.getMainImageUrl();
            
            // mainImageUrl이 비어있으면 images[0] 사용
            if ((this.mainImageUrl == null || this.mainImageUrl.isEmpty()) 
                && this.images != null && !this.images.isEmpty()) {
                this.mainImageUrl = this.images.get(0);
            }

            this.gender = accompany.getGender();
            this.ageGroup = accompany.getAgeGroup() != null ? accompany.getAgeGroup() : new HashSet<>();
            this.category = accompany.getCategory() != null ? accompany.getCategory() : new HashSet<>();
            this.tag = accompany.getTag() != null ? accompany.getTag() : new ArrayList<>();
            
            this.member = accompany.getParticipants() != null 
                ? accompany.getParticipants().stream()
                    .map(UserSimpleDTO::new)
                    .collect(Collectors.toSet())
                : new HashSet<>();
                
            this.applyMember = accompany.getApplicants() != null 
                ? accompany.getApplicants().stream()
                    .map(UserSimpleDTO::new)
                    .collect(Collectors.toSet())
                : new HashSet<>();
            
            this.currentParticipants = this.member.size();
            this.maxRecruit = accompany.getMaxRecruit();
            this.likeCount = accompany.getLikeCount();
            this.postDate = accompany.getPostDate();
            this.updateDate = accompany.getUpdateDate();
            this.views = accompany.getViews();

            this.accompanyStatus = accompany.getStatus() != null
                    ? accompany.getStatus().name()
                    : "RECRUITING";

            this.userApplicationStatus = null;

        } catch (Exception e) {
            System.err.println("❌ AccompanyDetailResponse 생성 중 오류: " + e.getMessage());
            throw e;
        }
    }
    
    public void setUserApplicationStatus(String userApplicationStatus) {
        this.userApplicationStatus = userApplicationStatus;
    }
    
    @Getter
    @Setter
    public static class UserSimpleDTO {
        private Long userId;
        private String nickname;
        private String profileImage;
        
        public UserSimpleDTO(User user) {
            this.userId = user.getUserId();
            this.nickname = user.getNickname();
            this.profileImage = user.getProfileImage();
        }
    }
}
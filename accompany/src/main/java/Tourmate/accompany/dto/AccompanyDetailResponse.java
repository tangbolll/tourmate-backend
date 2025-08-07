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
            this.userApplicationStatus = calculateUserApplicationStatus(accompany, requestingUserId);
            
        } catch (Exception e) {
            System.err.println("❌ AccompanyDetailResponse 생성 중 오류: " + e.getMessage());
            throw e;
        }
    }

    // 🔥 사용자 신청 상태를 계산하는 헬퍼 메서드
    private String calculateUserApplicationStatus(Accompany accompany, Long requestingUserId) {
    System.out.println("🔍 calculateUserApplicationStatus 시작");
    System.out.println("  - accompanyId: " + accompany.getId());
    System.out.println("  - requestingUserId: " + requestingUserId);
    
    if (requestingUserId == null) {
        System.out.println("  ❌ requestingUserId가 null");
        return null;
    }
    
    // 호스트인 경우
    if (accompany.getHost() != null) {
        System.out.println("  - hostId: " + accompany.getHost().getUserId());
        if (accompany.getHost().getUserId().equals(requestingUserId)) {
            System.out.println("  ✅ 호스트임 - 신청 상태 없음");
            return null; // 호스트는 신청 상태가 없음
        }
    }
    
    // 이미 참가자인 경우
    if (accompany.getParticipants() != null) {
        System.out.println("  - 참가자 수: " + accompany.getParticipants().size());
        accompany.getParticipants().forEach(p -> 
            System.out.println("    참가자 ID: " + p.getUserId())
        );
        
        boolean isParticipant = accompany.getParticipants().stream()
                .anyMatch(participant -> participant.getUserId().equals(requestingUserId));
        if (isParticipant) {
            System.out.println("  ✅ 이미 참가자임 - ACCEPTED");
            return "ACCEPTED";
        }
    }
    
    // 신청자인 경우
    if (accompany.getApplicants() != null) {
        System.out.println("  - 신청자 수: " + accompany.getApplicants().size());
        accompany.getApplicants().forEach(a -> 
            System.out.println("    신청자 ID: " + a.getUserId())
        );
        
        boolean isApplicant = accompany.getApplicants().stream()
                .anyMatch(applicant -> applicant.getUserId().equals(requestingUserId));
        if (isApplicant) {
            System.out.println("  ✅ 신청자임 - PENDING");
            return "PENDING";
        }
    }
    
    // 신청하지 않은 경우
    System.out.println("  ❌ 신청하지 않음 - null");
    return null;
}

    // setter 메서드 (기존 호환성 유지)
    public void setUserApplicationStatus(String userApplicationStatus) {
        this.userApplicationStatus = userApplicationStatus;
    }
}
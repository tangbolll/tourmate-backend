package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import lombok.Getter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
public class AccompanyFeedDto {

    private final Long Id;
    private final String title;
    private final String location;
    private List<String> images;
    private final LocalDate tripStartDate;
    private final LocalDate tripEndDate;
    private final String mainImageUrl;
    private final String nickname;
    private Set<UserResponse> member;
    private long currentParticipants;
    private long maxRecruit;
    private String accompanyStatus;
    private String userApplicationStatus;
    private String gender;
    private Set<String> ageGroup;

    private Set<String> category;
    private List<String> tag;



    // Accompany 엔티티를 이 DTO로 변환하는 생성자
    public AccompanyFeedDto(Accompany accompany, String userApplicationStatus) {
        this.Id = accompany.getId();
        this.title = accompany.getTitle();
        this.location = accompany.getLocation();
        this.images = accompany.getImageUrls() != null
                ? new ArrayList<>(accompany.getImageUrls())
                : new ArrayList<>();
        this.tripStartDate = accompany.getTripStartDate();
        this.tripEndDate = accompany.getTripEndDate();
        this.nickname = accompany.getHost().getNickname();
        this.member = accompany.getParticipants().stream()
                .map(UserResponse::new)
                .collect(Collectors.toSet());
        this.currentParticipants = this.member.size();
        this.maxRecruit = accompany.getMaxRecruit();
        this.mainImageUrl = accompany.getImageUrls().stream().findFirst().orElse(null);
        this.accompanyStatus = accompany.getStatus() != null
                ? accompany.getStatus().name()
                : "RECRUITING";
        this.userApplicationStatus = userApplicationStatus; // 여기서 값을 넣음
        this.tag = accompany.getTag();
        this.gender = accompany.getGender();
        this.ageGroup = accompany.getAgeGroup();
        this.category = accompany.getCategory();
    }
    // setter 메서드 (기존 호환성 유지)
    public void setUserApplicationStatus(String userApplicationStatus) {
        this.userApplicationStatus = userApplicationStatus;
    }
}

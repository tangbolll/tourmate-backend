package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.AccompanyStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class AccompanyApplicationStatusDto {

    // 목록에 보여줄 최소한의 정보
    private final Long Id;
    private final String title;
    private final String location;
    private List<String> images;
    private final String mainImageUrl;
    private final LocalDate tripStartDate;
    private LocalDate tripEndDate;
    private final String nickname;
    private final String accompanyStatus ; // "PENDING", "ACCEPTED" 등 나의 신청 상태
    private String userApplicationStatus;


    // AccompanyStatus 엔티티를 이 DTO로 변환하는 생성자
    public AccompanyApplicationStatusDto(AccompanyStatus application) {
        Accompany accompany = application.getAccompany(); // 신청 정보에서 동행 정보를 가져옴

        this.Id = accompany.getId();
        this.title = accompany.getTitle();
        this.location = accompany.getLocation();
        this.tripStartDate = accompany.getTripStartDate();
        this.tripEndDate = accompany.getTripEndDate();
        this.nickname = accompany.getHost().getNickname();
        this.accompanyStatus = accompany.getStatus() != null
                ? accompany.getStatus().name()
                : "RECRUITING";
        // ✨ mainImageUrl을 설정하는 로직
        String mainImage = null;
        if (accompany.getMainImageUrl() != null) {
            mainImage = accompany.getMainImageUrl();
        } else if (accompany.getImageUrls() != null && !accompany.getImageUrls().isEmpty()) {
            mainImage = accompany.getImageUrls().iterator().next();
        }
        this.mainImageUrl = mainImage;
        this.userApplicationStatus = null;

    }
    // setter 메서드 (기존 호환성 유지)
    public void setUserApplicationStatus(String userApplicationStatus) {
        this.userApplicationStatus = userApplicationStatus;
    }
}

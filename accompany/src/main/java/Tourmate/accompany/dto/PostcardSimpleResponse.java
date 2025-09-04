package Tourmate.accompany.dto;

import java.time.LocalDateTime;
import java.time.LocalDate;

import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardScrap;
import lombok.Data;

@Data
public class PostcardSimpleResponse {
    private Long postcardId;
    private String title;
    private String imageUrl;
    private String author;
    private int scrapCount;
    private int likeCount;
    private String content;
    private LocalDateTime createdAt;
    private String location;
    private LocalDateTime scrappedAt; // 스크랩한 날짜 추가
    private LocalDate startDate; // 여행 시작일 추가
    private int publicScope;
    private Long postcardTypeId;
    private String profileImage; // Added

    // 기존 생성자 수정
    public PostcardSimpleResponse(Postcard postcard) {
        this.postcardId = postcard.getId();
        this.title = postcard.getTitle();
        this.imageUrl = postcard.getImageUrl();
        this.author = postcard.getUser().getNickname();
        this.scrapCount = postcard.getScrapCount();
        this.likeCount = postcard.getLikeCount();
        this.content = postcard.getContent();
        this.createdAt = postcard.getCreatedAt();
        this.location = postcard.getLocation();
        this.startDate = postcard.getStartDate(); // 여행 시작일
        this.scrappedAt = null;
        this.postcardTypeId = postcard.getPostcardType();
        this.publicScope = postcard.getPublicScope();
        this.profileImage = postcard.getUser().getProfileImage(); // Added
    }

    // PostcardScrap을 받는 생성자 수정
    public PostcardSimpleResponse(PostcardScrap postcardScrap) {
        Postcard postcard = postcardScrap.getPostcard();
        this.postcardId = postcard.getId();
        this.title = postcard.getTitle();
        this.imageUrl = postcard.getImageUrl();
        this.author = postcard.getUser().getNickname();
        this.scrapCount = postcard.getScrapCount();
        this.likeCount = postcard.getLikeCount();
        this.content = postcard.getContent();
        this.createdAt = postcard.getCreatedAt();
        this.location = postcard.getLocation();
        this.startDate = postcard.getStartDate(); // 여행 시작일
        this.scrappedAt = postcardScrap.getCreatedAt(); // 스크랩 시간
        this.postcardTypeId = postcard.getPostcardType();
        this.publicScope = postcard.getPublicScope();

        this.profileImage = postcard.getUser().getProfileImage(); // Added
    }

    // getter 메소드들도 추가
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getScrappedAt() {
        return scrappedAt;
    }

    // getter 추가
    public LocalDate getStartDate() {
        return startDate;
    }
    
    // ✅ 추가된 필드에 대한 getter
    public Long getPostcardTypeId() {
        return this.postcardTypeId;
    }

    // Add getter for profileImage
    public String getProfileImage() {
        return profileImage;
    }
}
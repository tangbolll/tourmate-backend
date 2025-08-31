package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PostcardPublicResponse {
    private Long postcardId;
    
    // 엔티티 대신 필요한 폴더 정보만 포함
    private Long folderId;
    private String folderTitle;

    // 공유엽서일 경우만
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;

    private String content;
    private String imageUrl;
    private String typeImageUrl; // <- 타입 이미지 경로
    private Long userId;
    private String author;
    private LocalDateTime createdAt;
    private String location;
    private int publicScope = 0;
    private long likeCount;
    private long scrapCount;

    public PostcardPublicResponse(Postcard postcard) {
        // 기존 필드 매핑
        this.postcardId = postcard.getId();
        
        // 폴더 정보를 안전하게 매핑
        if (postcard.getFolder() != null) {
            this.folderId = postcard.getFolder().getId();
            this.folderTitle = postcard.getFolder().getTitle();
        }
        
        this.title = postcard.getTitle();
        this.startDate = postcard.getStartDate();
        this.endDate = postcard.getEndDate();
        this.content = postcard.getContent();
        this.imageUrl = postcard.getImageUrl();
        this.userId = postcard.getUser().getUserId();
        this.author = postcard.getUser().getNickname();
        this.createdAt = postcard.getCreatedAt();
        this.location = postcard.getLocation();
        this.publicScope = postcard.getPublicScope();
        this.likeCount = postcard.getLikeCount();
        this.scrapCount = postcard.getScrapCount();

        // 내부에서 타입 이미지 URL 할당
        if (postcard.getPostcardType() != null) {
            this.typeImageUrl = PostcardImageType.fromCode(postcard.getPostcardType()).getImageUrl();
        } else {
            this.typeImageUrl = PostcardImageType.TYPE1.getImageUrl();
        }
    }
}
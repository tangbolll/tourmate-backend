package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PostcardResponse {
    private Long postcardId;
    private Long folderId;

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

    public PostcardResponse(Postcard postcard) {
        // 기존 필드 매핑
        this.postcardId = postcard.getId();
        if (postcard.getFolder() != null) {
            this.folderId = postcard.getFolder().getId();
        }
        this.title = postcard.getTitle();
        this.startDate = postcard.getStartDate();
        this.endDate = postcard.getEndDate();
        this.content = postcard.getContent();
        this.imageUrl = postcard.getImageUrl();
        this.userId = postcard.getUser().getUserId();
        this.author = postcard.getUser().getNickname();
        this.createdAt = postcard.getCreatedAt();
        this.publicScope = postcard.getPublicScope();
        this.location = postcard.getLocation();
        // 내부에서 타입 이미지 URL 할당
        if (postcard.getPostcardType() != null) {
            this.typeImageUrl = PostcardImageType.fromCode(postcard.getPostcardType()).getImageUrl();
        } else {
            this.typeImageUrl = PostcardImageType.TYPE1.getImageUrl();
        }

    }
}

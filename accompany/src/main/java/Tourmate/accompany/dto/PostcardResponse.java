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
        // --- 1. Postcard의 고유 정보 매핑 ---
        this.postcardId = postcard.getId();
        this.content = postcard.getContent();
        this.imageUrl = postcard.getImageUrl();
        this.userId = postcard.getUser().getUserId();
        this.author = postcard.getUser().getNickname();
        this.createdAt = postcard.getCreatedAt();
        this.publicScope = postcard.getPublicScope();
        this.location = postcard.getLocation(); // Postcard의 location을 사용할 경우

        if (postcard.getPostcardType() != null) {
            this.typeImageUrl = PostcardImageType.fromCode(postcard.getPostcardType()).getImageUrl();
        } else {
            this.typeImageUrl = PostcardImageType.TYPE1.getImageUrl();
        }

        // --- 2. PostcardFolder의 정보 매핑 ---
        // Postcard가 가지고 있는 Folder 객체에서 폴더 관련 정보를 가져옵니다.
        if (postcard.getFolder() != null) {
            PostcardFolder folder = postcard.getFolder();
            this.folderId = folder.getId();
            this.title = folder.getTitle();         // ⬅️ 이제 폴더의 제목만 사용
            this.startDate = folder.getStartDate(); // ⬅️ 이제 폴더의 시작일만 사용
            this.endDate = folder.getEndDate();     // ⬅️ 이제 폴더의 종료일만 사용
        }
    }
}

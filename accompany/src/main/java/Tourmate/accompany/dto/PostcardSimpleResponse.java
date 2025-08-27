package Tourmate.accompany.dto;

import java.time.LocalDateTime;

import Tourmate.accompany.domain.Postcard;
import lombok.Data;

@Data
public class PostcardSimpleResponse {
    private Long postcardId;
    private String title;
    private String imageUrl;
    private String author;
    private int scrapCount;
    private int likeCount; 
    private LocalDateTime createdAt;
    private String location;

    public PostcardSimpleResponse(Postcard postcard) {
        this.postcardId = postcard.getId();
        this.title = postcard.getTitle();
        this.imageUrl = postcard.getImageUrl();
        this.author = postcard.getUser().getNickname();
        this.scrapCount = postcard.getScrapCount();
        this.likeCount = postcard.getLikeCount();
        this.createdAt = postcard.getCreatedAt();
        this.location = postcard.getLocation();
    }
        // getter 메소드들도 추가
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getLocation() {
        return location;
    }
}

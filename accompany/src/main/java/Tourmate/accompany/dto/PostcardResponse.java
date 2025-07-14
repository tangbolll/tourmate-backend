package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostcardResponse {
    private Long postcardId;
    private String title;
    private String content;
    private String imageUrl;
    private Long userId;
    private String author;
    private Long tourId;
    private LocalDateTime createdAt;

    public PostcardResponse(Postcard postcard) {
        this.postcardId = postcard.getId();
        this.title = postcard.getTitle();
        this.content = postcard.getContent();
        this.imageUrl = postcard.getImageUrl();
        this.userId = postcard.getUser().getUserId();
        this.author = postcard.getUser().getNickname(); // Assuming User has a getNickname() method
        this.tourId = postcard.getMyTour().getId();
        this.createdAt = postcard.getCreatedAt();
    }
}

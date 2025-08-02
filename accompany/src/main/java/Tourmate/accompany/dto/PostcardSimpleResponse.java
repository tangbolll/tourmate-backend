package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import lombok.Data;

@Data
public class PostcardSimpleResponse {
    private Long postcardId;
    private String title;
    private String imageUrl;
    private String author;
    private int scrapCount; // 스크랩 횟수 추가
    private int likeCount; // 좋아요 횟수 추가

    public PostcardSimpleResponse(Postcard postcard) {
        this.postcardId = postcard.getId();
        this.title = postcard.getTitle();
        this.imageUrl = postcard.getImageUrl();
        this.author = postcard.getUser().getNickname();
        this.scrapCount = postcard.getScrapCount(); // 스크랩 횟수 설정
        this.likeCount = postcard.getLikeCount(); // 좋아요 횟수 설정
    }
}

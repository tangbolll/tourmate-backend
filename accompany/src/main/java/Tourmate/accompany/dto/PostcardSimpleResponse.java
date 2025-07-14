package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import lombok.Data;

@Data
public class PostcardSimpleResponse {
    private Long postcardId;
    private String title;
    private String imageUrl;
    private String author;

    public PostcardSimpleResponse(Postcard postcard) {
        this.postcardId = postcard.getId();
        this.title = postcard.getTitle();
        this.imageUrl = postcard.getImageUrl();
        this.author = postcard.getUser().getNickname();
    }
}

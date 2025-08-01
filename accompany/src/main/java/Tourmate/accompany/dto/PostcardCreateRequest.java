package Tourmate.accompany.dto;

import lombok.Data;

@Data
public class PostcardCreateRequest {
    private String content;
    private String imageUrl;
    private Long postcardType;
}

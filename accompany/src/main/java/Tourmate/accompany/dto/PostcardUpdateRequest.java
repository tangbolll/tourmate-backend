package Tourmate.accompany.dto;

import lombok.Data;

@Data
public class PostcardUpdateRequest {
    private String title;
    private String content;
    private String imageUrl;
}

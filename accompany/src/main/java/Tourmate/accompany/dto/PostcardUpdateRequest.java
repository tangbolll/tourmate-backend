package Tourmate.accompany.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PostcardUpdateRequest {
    private Boolean isFavorite;

    // 아래 3개 변수는 공유엽서(isFavorite == True)일 때
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long postcardType;


    private String content;
    private String imageUrl;
}
